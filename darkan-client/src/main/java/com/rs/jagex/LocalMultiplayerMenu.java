package com.rs.jagex;

import com.rs.Loader;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.net.SocketException;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** Desktop setup dialogs for multiplayer controls on the cache title screen. */
public final class LocalMultiplayerMenu {
	static final int TITLE_GROUP = 744;
	private static final int TITLE_ROOT = TITLE_GROUP << 16 | 17;
	private static final int LOGIN_SLOT = TITLE_GROUP << 16 | 26;
	private static final int HOST = -106;
	private static final int JOIN = -107;
	private static final int HOVER = -108;
	private static final int LOGIN_HANDSHAKE = 14;
	private static final AtomicReference<InetSocketAddress> pendingGuest = new AtomicReference<>();
	private static Supplier<String> invitedAddress;
	private static Consumer<String> invite;
	private static Function<String, InetAddress> privateAddress;
	private static BiFunction<InetSocketAddress, String, String> openGuestSaveLink;
	private static InetSocketAddress guestTarget;
	private static boolean dialogOpen;
	private static IComponentDefinitions hostButton;

	private LocalMultiplayerMenu() {
	}

	public static void configure(Supplier<String> currentInvite, Consumer<String> setInvite,
			Function<String, InetAddress> parseAddress) {
		invitedAddress = currentInvite;
		invite = setInvite;
		privateAddress = parseAddress;
	}

	/** Supplies the guest save link, which returns null once the host accepts a save or an error message. */
	public static void configureGuestSaves(BiFunction<InetSocketAddress, String, String> openLink) {
		openGuestSaveLink = openLink;
	}

	/** Starts the title screen in guest mode for {@code --join}. */
	public static void presetGuest(InetSocketAddress target) {
		guestTarget = target;
	}

	/** Sends the chosen character's local save to the host, or returns why it could not. */
	static String openGuestLink(String username) {
		if (guestTarget == null || openGuestSaveLink == null)
			return null;
		try {
			return openGuestSaveLink.apply(guestTarget, username);
		} catch (RuntimeException error) {
			error.printStackTrace();
			return "Could not send your save to the host.";
		}
	}

	static void attach(Interface title) {
		if (invite == null || title.components.length != 135 || title.components[17] == null)
			return;
		title.components = Arrays.copyOf(title.components, title.components.length + 4);
		title.iComponentDefinitions = null;
		hostButton = cornerButton(title, 135, "Host a Game", 123, HOST);
		cornerButton(title, 137, "Join a Game", 12, JOIN);
	}

	private static IComponentDefinitions cornerButton(Interface title, int index, String label, int right, int action) {
		IComponentDefinitions background = cornerWidget(title, index, right, ComponentType.FIGURE);
		background.filled = true;
		background.color = 0x272119;
		IComponentDefinitions text = cornerWidget(title, index + 1, right, ComponentType.TEXT);
		text.fontId = title.components[79].fontId;
		text.shadow = true;
		text.color = 0xf4ece9;
		text.textVerticalAli = text.textHorizontalAli = 1;
		text.text = label;
		text.usesScripts = true;
		text.anObjectArray1386 = new Object[]{action};
		text.onMouseHoverScript = new Object[]{HOVER, 0xffd884};
		text.onMouseLeaveScript = new Object[]{HOVER, text.color};
		return text;
	}

	private static IComponentDefinitions cornerWidget(Interface title, int index, int right, ComponentType type) {
		IComponentDefinitions widget = new IComponentDefinitions();
		widget.idHash = TITLE_GROUP << 16 | index;
		widget.parent = TITLE_ROOT;
		widget.type = type;
		widget.aspectXType = widget.aspectYType = 2;
		widget.basePositionX = right;
		widget.basePositionY = 12;
		widget.baseWidth = 105;
		widget.baseHeight = 27;
		title.components[index] = widget;
		return widget;
	}

	static boolean handles(int script) {
		return script <= HOST && script >= HOVER;
	}

	static void handle(HookRequest hook, int script) {
		if (hook.source == null || hook.source.parent != TITLE_ROOT || client.BASE_WINDOW_ID != TITLE_GROUP
				|| Login.getLoginStage() != LoginStage.NONE_2)
			return;
		switch (script) {
			case HOST -> openHost();
			case JOIN -> openJoin(guestTarget);
			case HOVER -> {
				hook.source.color = (Integer) hook.params[1];
				IComponentDefinitions.redrawComponent(hook.source);
			}
			default -> { }
		}
	}

	static InetSocketAddress guestTarget() {
		return guestTarget;
	}

	static void updateTitle() {
		if (hostButton == null || client.BASE_WINDOW_ID != TITLE_GROUP)
			return;
		String label = invitedAddress.get().isEmpty() ? "Host a Game" : "Hosting";
		if (!label.equals(hostButton.text)) {
			hostButton.text = label;
			IComponentDefinitions.redrawComponent(hostButton);
		}
		InetSocketAddress selected = pendingGuest.getAndSet(null);
		if (selected != null) {
			guestTarget = selected;
			SubInterface open = (SubInterface) client.OPEN_INTERFACES.get(LOGIN_SLOT);
			if (open == null || open.interfaceId != LocalCharacterMenu.GROUP)
				IdentiKitIndexLoader.openSub(LOGIN_SLOT, new SubInterface(LocalCharacterMenu.GROUP, 3), null, true);
			IComponentDefinitions slot = IComponentDefinitions.getDefs(LOGIN_SLOT);
			slot.hidden = false;
			LocalCharacterMenu.showGuestSignIn();
		}
	}

	static void returnToLocal() {
		guestTarget = null;
	}

	static void openHost() {
		SwingUtilities.invokeLater(() -> {
			SetupDialog form = new SetupDialog("Host a game");
			String invited = invitedAddress.get();
			form.field("Friend's LAN or Tailscale IPv4 address", invited, 24);
			int port = Loader.getPort(Loader.DEFAULT_WORLD);
			JTextArea targets = new JTextArea(hostAddresses(), 3, 24);
			targets.setEditable(false);
			form.content.add(new JLabel("Share an address on your friend's network and port " + port + "."));
			form.content.add(new JScrollPane(targets));
			form.status.setText(invited.isEmpty() ? "Hosting is off." : "Hosting for " + invited + ".");
			JButton stop = form.action("Stop Hosting", () -> {
				invite.accept(null);
				form.dialog.dispose();
			});
			stop.setEnabled(!invited.isEmpty());
			form.submit(invited.isEmpty() ? "Start Hosting" : "Update Invite", () -> {
				try {
					invite.accept(form.address.getText().strip());
					form.dialog.dispose();
				} catch (IllegalArgumentException error) {
					form.status.setText(error.getMessage());
				}
			});
			form.open();
		});
	}

	static void openJoin(InetSocketAddress current) {
		SwingUtilities.invokeLater(() -> {
			SetupDialog form = new SetupDialog("Join a game");
			form.field("Host's LAN or Tailscale IPv4 address", current == null ? "" : current.getHostString(), 24);
			JTextField port = form.field("Game port", Integer.toString(current == null ? Loader.WORLD_PORT : current.getPort()), 8);
			form.status.setText("Ask the host to invite your IP address first.");
			form.submit("Join", () -> {
				InetSocketAddress target;
				try {
					target = joinTarget(form.address.getText().strip(), port.getText().strip());
				} catch (IllegalArgumentException error) {
					form.status.setText(error.getMessage());
					return;
				}
				form.primary.setEnabled(false);
				form.status.setText("Checking the host's world…");
				new SwingWorker<Boolean, Void>() {
					@Override
					protected Boolean doInBackground() {
						return canJoin(target);
					}

					@Override
					protected void done() {
						if (!form.dialog.isDisplayable())
							return;
						try {
							if (get()) {
								pendingGuest.set(target);
								form.dialog.dispose();
								return;
							}
						} catch (InterruptedException interrupted) {
							Thread.currentThread().interrupt();
						} catch (java.util.concurrent.ExecutionException error) {
							error.printStackTrace();
						}
						form.status.setText("Could not join. Check the address, port and host's invite.");
						form.primary.setEnabled(true);
					}
				}.execute();
			});
			form.open();
		});
	}

	private static InetSocketAddress joinTarget(String address, String portText) {
		InetAddress host = privateAddress.apply(address);
		if (!portText.matches("[0-9]{1,5}"))
			throw new IllegalArgumentException("Enter a game port from 1 to 65535.");
		int port = Integer.parseInt(portText);
		if (port < 1 || port > 65535)
			throw new IllegalArgumentException("Enter a game port from 1 to 65535.");
		if (port == Loader.getPort(Loader.DEFAULT_WORLD)) {
			try {
				if (host.isLoopbackAddress() || NetworkInterface.getByInetAddress(host) != null)
					throw new IllegalArgumentException("Enter your friend's address and port.");
			} catch (SocketException error) {
				throw new IllegalArgumentException("Could not check local network addresses.", error);
			}
		}
		return new InetSocketAddress(host, port);
	}

	private static boolean canJoin(InetSocketAddress target) {
		try (Socket socket = new Socket()) {
			socket.connect(target, 2500);
			socket.setSoTimeout(2500);
			socket.getOutputStream().write(LOGIN_HANDSHAKE);
			return socket.getInputStream().read() == 0;
		} catch (IOException error) {
			return false;
		}
	}

	private static String hostAddresses() {
		try (var interfaces = NetworkInterface.networkInterfaces()) {
			String addresses = interfaces.flatMap(NetworkInterface::inetAddresses)
					.filter(address -> !address.isLoopbackAddress())
					.map(InetAddress::getHostAddress)
					.map(address -> {
						try {
							return privateAddress.apply(address).getHostAddress();
						} catch (IllegalArgumentException ignored) {
							return null;
						}
					})
					.filter(Objects::nonNull).distinct().sorted()
					.collect(java.util.stream.Collectors.joining("\n"));
			return addresses.isEmpty() ? "No LAN or Tailscale IPv4 address found." : addresses;
		} catch (SocketException error) {
			return "Could not list local network addresses.";
		}
	}

	private static final class SetupDialog {
		final JDialog dialog;
		final JPanel content = new JPanel();
		final JPanel actions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 6, 0));
		final JLabel status = new JLabel(" ");
		JTextField address;
		JButton primary;

		SetupDialog(String title) {
			dialog = new JDialog(Loader.INSTANCE.clientFrame, title, true);
			dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
			JPanel body = new JPanel(new BorderLayout(0, 10));
			body.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
			content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
			JPanel footer = new JPanel(new GridLayout(2, 1, 0, 6));
			footer.add(status);
			footer.add(actions);
			body.add(content, BorderLayout.CENTER);
			body.add(footer, BorderLayout.SOUTH);
			dialog.setContentPane(body);
			dialog.getRootPane().registerKeyboardAction(event -> dialog.dispose(),
					KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
			action("Cancel", dialog::dispose);
		}

		JTextField field(String label, String value, int columns) {
			JTextField field = new JTextField(value, columns);
			JLabel name = new JLabel(label);
			name.setLabelFor(field);
			name.setAlignmentX(Component.LEFT_ALIGNMENT);
			field.setAlignmentX(Component.LEFT_ALIGNMENT);
			field.setMaximumSize(field.getPreferredSize());
			content.add(name);
			content.add(field);
			content.add(Box.createVerticalStrut(8));
			if (address == null)
				address = field;
			return field;
		}

		JButton action(String label, Runnable action) {
			JButton button = new JButton(label);
			button.addActionListener(event -> action.run());
			actions.add(button);
			return button;
		}

		void submit(String label, Runnable action) {
			primary = action(label, action);
			dialog.getRootPane().setDefaultButton(primary);
		}

		void open() {
			if (dialogOpen) {
				dialog.dispose();
				return;
			}
			dialog.pack();
			dialog.setMinimumSize(new java.awt.Dimension(390, dialog.getHeight()));
			dialog.setSize(Math.max(445, dialog.getWidth()), dialog.getHeight());
			dialog.setLocationRelativeTo(dialog.getOwner());
			dialogOpen = true;
			try {
				SwingUtilities.invokeLater(address::requestFocusInWindow);
				dialog.setVisible(true);
			} finally {
				dialogOpen = false;
			}
		}
	}
}
