package inefficient;

import edu.umd.cs.findbugs.annotations.ExpectWarning;
import edu.umd.cs.findbugs.annotations.NoWarning;

/**
 * Test cases for ICA_TOSTRING_WHEN_APPENDING (InefficientAppendingCharSequence).
 *
 * @see <a href="https://github.com/spotbugs/spotbugs/issues/704">Issue #704</a>
 */
class InefficientAppendingCharSequenceDemo {

    // --- StringBuilder as argument source ---

    @ExpectWarning("ICA")
    String appendStringBuilderToString(StringBuilder sb, StringBuilder other) {
        return sb.append(other.toString()).toString();
    }

    @NoWarning("ICA")
    String appendStringBuilderDirect(StringBuilder sb, StringBuilder other) {
        return sb.append(other).toString();
    }

    // --- StringBuffer as argument source ---

    @ExpectWarning("ICA")
    String appendStringBufferToString(StringBuilder sb, StringBuffer buf) {
        return sb.append(buf.toString()).toString();
    }

    @NoWarning("ICA")
    String appendStringBufferDirect(StringBuilder sb, StringBuffer buf) {
        return sb.append(buf).toString();
    }

    // --- CharSequence interface as argument source ---

    @ExpectWarning("ICA")
    String appendCharSequenceToString(StringBuilder sb, CharSequence cs) {
        return sb.append(cs.toString()).toString();
    }

    @NoWarning("ICA")
    String appendCharSequenceDirect(StringBuilder sb, CharSequence cs) {
        return sb.append(cs).toString();
    }

    // --- No warning: appending a plain String is fine ---

    @NoWarning("ICA")
    String appendStringLiteral(StringBuilder sb) {
        return sb.append("hello").toString();
    }

    @NoWarning("ICA")
    String appendStringVariable(StringBuilder sb, String s) {
        return sb.append(s).toString();
    }

    // --- No warning: String.toString() is a no-op and already a String ---

    @NoWarning("ICA")
    String appendStringToString(StringBuilder sb, String s) {
        return sb.append(s.toString()).toString();
    }

    // --- StringBuffer as append target ---

    @ExpectWarning("ICA")
    String appendToStringBuffer(StringBuffer buf, StringBuilder other) {
        return buf.append(other.toString()).toString();
    }

    @NoWarning("ICA")
    String appendToStringBufferDirect(StringBuffer buf, StringBuilder other) {
        return buf.append(other).toString();
    }
}
