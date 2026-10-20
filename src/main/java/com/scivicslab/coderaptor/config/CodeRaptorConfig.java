package com.scivicslab.coderaptor.config;

import io.quarkus.runtime.annotations.StaticInitSafe;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.nio.file.Path;

/**
 * Application-wide configuration for code-raptor.
 * Override defaults at runtime with -D system properties:
 *   -Dcode.raptor.works-dir=/other/path
 */
@ApplicationScoped
public class CodeRaptorConfig {

    @ConfigProperty(name = "code.raptor.works-dir", defaultValue = "${user.home}/works")
    String worksDirRaw;

    @ConfigProperty(name = "code.raptor.editor-url", defaultValue = "")
    String editorUrl;

    /**
     * Returns the resolved works directory path.
     * Expands leading ~/ to the user home directory.
     */
    public Path getWorksDir() {
        String dir = worksDirRaw;
        if (dir.startsWith("~/")) {
            dir = System.getProperty("user.home") + dir.substring(1);
        }
        return Path.of(dir);
    }

    /**
     * Returns where the code editor is served, relative to the portal page (for example {@code editor/}), or an empty
     * string when the editor is the code-server of the same host on port 8080.
     */
    public String getEditorUrl() {
        return editorUrl == null ? "" : editorUrl.trim();
    }

    /**
     * Returns the directory where code-raptor stores its own data
     * (Lucene indexes, etc.). Located at <works-dir>/.code-raptor/
     */
    public Path getDataDir() {
        return getWorksDir().resolve(".code-raptor");
    }
}
