/*
 * SpotBugs - Find Bugs in Java programs
 * Copyright (C) 2024, SpotBugs contributors
 *
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 2.1 of the License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
 */

package edu.umd.cs.findbugs.detect;

import java.util.Set;

import org.apache.bcel.Const;
import org.apache.bcel.classfile.Method;

import edu.umd.cs.findbugs.BugInstance;
import edu.umd.cs.findbugs.BugReporter;
import edu.umd.cs.findbugs.OpcodeStack;
import edu.umd.cs.findbugs.bcel.OpcodeStackDetector;

/**
 * Detects the pattern {@code appendable.append(charSequence.toString())} where
 * the intermediate {@link String} allocation is unnecessary. Since
 * {@link Appendable} already defines {@code append(CharSequence)}, the
 * {@code toString()} call can be dropped entirely.
 *
 * <p>Examples:
 * <pre>
 *   // flagged — unnecessary toString()
 *   sb.append(builder.toString());
 *   writer.append(buffer.toString());
 *
 *   // preferred — no intermediate String
 *   sb.append(builder);
 *   writer.append(buffer);
 * </pre>
 *
 * @see <a href="https://github.com/spotbugs/spotbugs/issues/704">Issue #704</a>
 */
public class InefficientAppendingCharSequence extends OpcodeStackDetector {

    private static final Set<String> CHAR_SEQUENCE_TYPES = Set.of(
            "java/lang/StringBuilder",
            "java/lang/StringBuffer",
            "java/lang/CharSequence");

    private static final Set<String> APPENDABLE_TYPES = Set.of(
            "java/lang/StringBuilder",
            "java/lang/StringBuffer",
            "java/lang/Appendable",
            "java/io/Writer",
            "java/io/PrintStream",
            "java/io/PrintWriter");

    private final BugReporter bugReporter;
    private boolean toStringCalledOnCharSequence;

    public InefficientAppendingCharSequence(BugReporter bugReporter) {
        this.bugReporter = bugReporter;
    }

    @Override
    public void visit(Method obj) {
        toStringCalledOnCharSequence = false;
        super.visit(obj);
    }

    @Override
    public void sawOpcode(int seen) {
        if (seen == Const.INVOKEVIRTUAL || seen == Const.INVOKEINTERFACE) {
            String name = getNameConstantOperand();
            String sig = getSigConstantOperand();
            String cls = getClassConstantOperand();

            if ("toString".equals(name) && "()Ljava/lang/String;".equals(sig) && stack.getStackDepth() > 0) {
                OpcodeStack.Item receiver = stack.getStackItem(0);
                toStringCalledOnCharSequence = isCharSequenceType(receiver.getSignature());
                return;
            }

            if ("append".equals(name) && sig.startsWith("(Ljava/lang/String;)")
                    && toStringCalledOnCharSequence && APPENDABLE_TYPES.contains(cls)) {
                bugReporter.reportBug(new BugInstance(this, "ICA_TOSTRING_WHEN_APPENDING", NORMAL_PRIORITY)
                        .addClassAndMethod(this)
                        .addCalledMethod(this)
                        .addSourceLine(this));
            }
        }
        toStringCalledOnCharSequence = false;
    }

    private static boolean isCharSequenceType(String sig) {
        if (sig == null) {
            return false;
        }
        String cls = sig.startsWith("L") && sig.endsWith(";") ? sig.substring(1, sig.length() - 1) : sig;
        return CHAR_SEQUENCE_TYPES.contains(cls);
    }
}
