package com.example.server;

import com.example.shared.*;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;

public class AppServer extends UnicastRemoteObject implements IServer {
    private final Map<String, IClient> clients = new ConcurrentHashMap<>();
    private final Set<String> penaltyBox = Collections.synchronizedSet(new HashSet<>());
    private final Set<String> vibeCheckPassed = Collections.synchronizedSet(new HashSet<>());

    private boolean mercuryRetrograde = false;
    private boolean genZEnabled = false;
    private String currentMainCharacter = null;

    private final List<String> genZSlang = Arrays.asList(
            "slay!",
            "rel",
            "sigma",
            "rizz.",
            "no cap",
            "shook",
            "lowkey",
            "🔥"
    );
    private final Random random = new Random();

    public AppServer() throws RemoteException { super(); }

    @Override
    public synchronized void register(IClient client) throws RemoteException {
        String nick = client.getNickname();

        if (clients.containsKey(nick)) {
            System.err.println("[LOG] Rejestracja odrzucona: Nick " + nick + " jest już zajęty.");
            throw new RemoteException("NICK_TAKEN");
        }

        clients.put(nick, client);
        System.out.println("Do ploteczek dołączył: " + nick + " (Suma plotkar: " + clients.size() + ")");
    }

    @Override
    public synchronized void unregister(String nickname) throws RemoteException {
        clients.remove(nickname);
        System.out.println(nickname + " opuścił plotki");
    }

    @Override
    public void broadcastGossip(String nickname, String text) throws RemoteException {
        String processed = text;

        if (mercuryRetrograde) {
            processed = new StringBuilder(processed).reverse().toString();
        }

        if (genZEnabled) {
            String randomSlang = genZSlang.get(random.nextInt(genZSlang.size()));
            processed = processed + " " + randomSlang;
        }

        String finalNick = penaltyBox.contains(nickname) ? "🤡 " + nickname : nickname;
        boolean isMC = nickname.equals(currentMainCharacter);

        System.out.println("[CHAT] " + (isMC ? "QUEEN " : "") + finalNick + ": " + processed);

        Message msg = new Message(finalNick, processed, false, isMC, LocalDateTime.now());

        for (Map.Entry<String, IClient> entry : clients.entrySet()) {
            try {
                entry.getValue().receiveMessage(msg);
            } catch (Exception e) {
                System.err.println("[LOG] Nie można skonatkować się z " + entry.getKey() + ". Usuwanie sesji.");
                clients.remove(entry.getKey());
            }
        }
    }

    @Override
    public void sendSecret(String nickname, String text) throws RemoteException {
        List<String> others = new ArrayList<>(clients.keySet());
        others.remove(nickname);

        if (others.isEmpty()) {
            System.out.println("[LOG] Sekret od " + nickname + " nie dotarł (brak innych osób online)");
            return;
        }

        String target = others.get(new Random().nextInt(others.size()));
        System.out.println("[LOG] SEKRET WYCIEKŁ: " + nickname + " -> " + target);

        try {
            clients.get(target).receiveMessage(new Message(nickname, "[SEKRET] " + text, true, false, LocalDateTime.now()));
        } catch (Exception e) {
            clients.remove(target);
        }
    }

    @Override
    public void sendGlitterBomb(String target) throws RemoteException {
        if (clients.containsKey(target)) {
            System.out.println("[EVENT] GLITTER BOMB wysłany do użytkownika: " + target);
            try {
                clients.get(target).receiveGlitterBomb();
            } catch (Exception e) {
                clients.remove(target);
            }
        }
    }

    @Override
    public void activateMainCharacter(String nickname) throws RemoteException {
        this.currentMainCharacter = nickname;
        System.out.println("[EVENT] " + nickname + " JEST TERAZ MAIN CHARACTER");

        new Thread(() -> {
            try {
                Thread.sleep(30000);
                if(nickname.equals(currentMainCharacter)) {
                    currentMainCharacter = null;
                    System.out.println("[EVENT] Tryb MAIN CHARACTER zakończony dla " + nickname);
                }
            } catch (Exception e) {}
        }).start();
    }

    @Override
    public void startVibeCheck() throws RemoteException {
        System.out.println("[EVENT] VIBE CHECK ROZPOCZĘTY! 5 sekund na reakcję...");
        vibeCheckPassed.clear();
        for (IClient c : clients.values()) {
            try { c.triggerVibeCheck(); } catch (Exception e) {}
        }

        new Thread(() -> {
            try {
                Thread.sleep(5000);
                for (String nick : clients.keySet()) {
                    if (!vibeCheckPassed.contains(nick)) {
                        penaltyBox.add(nick);
                        System.out.println("[VIBE] " + nick + " FAILED! Dodano karę");
                    } else {
                        penaltyBox.remove(nick);
                        System.out.println("[VIBE] " + nick + " PASSED! Bezpieczny.");
                    }
                }
                broadcastGossip("SYSTEM", "Vibe check ended! Check who's the clown");
            } catch (Exception e) {}
        }).start();
    }

    @Override public void respondVibeCheck(String nickname) {
        vibeCheckPassed.add(nickname);
    }

    @Override public void setMercuryRetrograde(boolean active) {
        this.mercuryRetrograde = !this.mercuryRetrograde;
        System.out.println("[ADMIN] Retrogradacja merkurego przełączona: " + mercuryRetrograde);
    }

    @Override public void setGenZTranslator(boolean active) {
        this.genZEnabled = !this.genZEnabled;
        System.out.println("[ADMIN] Gen-Z translator: " + genZEnabled);
    }

    @Override public List<String> getActiveUsers() { return new ArrayList<>(clients.keySet()); }

    @Override
    public void sendPinkSlip(String target) throws RemoteException {
        if (clients.containsKey(target)) {
            System.out.println("[ADMIN] Kicking " + target);
            try {
                clients.get(target).forceLogout("YOU CAN'T SIT WITH US!");
            } catch (Exception e) {}
            clients.remove(target);
        }
    }

    public static void main(String[] args) {
        try {
            java.rmi.registry.LocateRegistry.createRegistry(1099);
            Naming.rebind("GossipServer", new AppServer());
            System.out.println("=====================================");
            System.out.println("    SERVER READY!    ");
            System.out.println("=====================================");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}