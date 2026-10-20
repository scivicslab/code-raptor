package com.scivicslab.coderaptor.resource;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The editor URL setting reaches the page as a JavaScript string, and cannot break out of it. */
class PortalEditorUrlTest {

    @Test
    void aRelativeUrlIsUnchanged() {
        assertEquals("editor/", PortalResource.jsStringContent("editor/"));
        assertEquals("", PortalResource.jsStringContent(""));
    }

    @Test
    void aQuoteOrBackslashCannotEndTheString() {
        String escaped = PortalResource.jsStringContent("a'b\\c");
        assertEquals("a\\'b\\\\c", escaped);
    }

    @Test
    void aScriptEndTagAndLineBreaksAreNotLeftInTheValue() {
        String escaped = PortalResource.jsStringContent("</script>\nx\ry");
        assertFalse(escaped.contains("<"));
        assertFalse(escaped.contains("\n"));
        assertFalse(escaped.contains("\r"));
        assertTrue(escaped.startsWith("\\u003c/script>"));
    }

    @Test
    void onlyTheEditorHelperBuildsTheDefaultAddressOfTheEditor() throws Exception {
        String source = java.nio.file.Files.readString(java.nio.file.Path.of(
            "src/main/java/com/scivicslab/coderaptor/resource/PortalResource.java"));
        int uses = source.split("location\\.hostname \\+ ':8080", -1).length - 1;
        assertEquals(1, uses, "a link to the editor is built from the host and port 8080 outside editorHost()");
    }
}
