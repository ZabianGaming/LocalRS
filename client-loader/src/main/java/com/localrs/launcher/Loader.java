package com.localrs.launcher;

import javax.swing.JOptionPane;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Starts the same local world and client as the release launch scripts. */
public final class Loader {
    private Loader() {
    }

    public static void main(String[] args) throws InterruptedException {
        boolean windows = System.getProperty("os.name").startsWith("Windows");
        Path installation = Path.of("").toAbsolutePath();
        String script = windows ? "run.bat" : "run.sh";
        if (!windows && !Files.isRegularFile(installation.resolve(script)))
            script = "run.command";

        try {
            if (!Files.isRegularFile(installation.resolve(script)))
                throw new IOException("Open this launcher from an extracted LocalRS installation.");
            ProcessBuilder launch = windows
                    ? new ProcessBuilder("cmd.exe", "/d", "/c", ".\\" + script)
                    : new ProcessBuilder("/bin/bash", "./" + script);
            int exitCode = launch.directory(installation.toFile()).inheritIO().start().waitFor();
            if (exitCode != 0)
                System.exit(exitCode);
        } catch (IOException error) {
            System.err.println(error.getMessage());
            if (!GraphicsEnvironment.isHeadless())
                JOptionPane.showMessageDialog(null, error.getMessage(), "LocalRS Launcher", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
