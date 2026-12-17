package com.rs;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.lang.reflect.InvocationTargetException;

/** Shows desktop startup progress while the local world starts off the Swing event thread. */
public final class StartupWindow {
	private static JFrame window;
	private static JLabel status;

	private StartupWindow() {
	}

	public static void show(String message) throws InterruptedException, InvocationTargetException {
		Loader.configureDisplayScaling();
		if (GraphicsEnvironment.isHeadless())
			return;
		SwingUtilities.invokeAndWait(() -> {
			if (window == null) {
				status = new JLabel(message);
				JProgressBar progress = new JProgressBar();
				progress.setIndeterminate(true);
				progress.setPreferredSize(new Dimension(300, progress.getPreferredSize().height));
				JPanel panel = new JPanel(new BorderLayout(0, 12));
				panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
				panel.add(status, BorderLayout.NORTH);
				panel.add(progress, BorderLayout.CENTER);
				window = new JFrame("Single RS 2012 — Starting");
				window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
				window.setResizable(false);
				window.setContentPane(panel);
				window.pack();
				window.setLocationRelativeTo(null);
				window.setVisible(true);
			} else {
				status.setText(message);
			}
		});
	}

	public static void showFailure(String stage) throws InterruptedException, InvocationTargetException {
		if (GraphicsEnvironment.isHeadless())
			return;
		SwingUtilities.invokeAndWait(() -> JOptionPane.showMessageDialog(window,
				new String[]{"Startup stopped while " + stage.toLowerCase(java.util.Locale.ROOT) + ".",
						"See the launcher output for details."},
				"Unable to start Single RS 2012", JOptionPane.ERROR_MESSAGE));
	}

	static void close() {
		SwingUtilities.invokeLater(() -> {
			if (window != null) {
				window.dispose();
				window = null;
				status = null;
			}
		});
	}
}
