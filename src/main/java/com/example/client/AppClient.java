package com.example.client;

import com.example.shared.*;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.function.Consumer;

public class AppClient extends UnicastRemoteObject implements IClient {
    private final String nickname;

    private Consumer<Message> messageHandler;
    private Runnable glitterHandler;
    private Runnable vibeCheckHandler;
    private Consumer<String> logoutHandler;

    public AppClient(String nickname) throws RemoteException {
        super();
        this.nickname = nickname;
    }

    public void setOnMessageReceived(Consumer<Message> h) { this.messageHandler = h; }
    public void setOnGlitterBomb(Runnable h) { this.glitterHandler = h; }
    public void setOnVibeCheck(Runnable h) { this.vibeCheckHandler = h; }
    public void setOnForceLogout(Consumer<String> h) { this.logoutHandler = h; }

    @Override
    public void receiveMessage(Message msg) throws RemoteException {
        if (messageHandler != null) messageHandler.accept(msg);
    }

    @Override
    public void receiveGlitterBomb() throws RemoteException {
        if (glitterHandler != null) glitterHandler.run();
    }

    @Override
    public void triggerVibeCheck() throws RemoteException {
        if (vibeCheckHandler != null) vibeCheckHandler.run();
    }

    @Override
    public void forceLogout(String reason) throws RemoteException {
        if (logoutHandler != null) logoutHandler.accept(reason);
    }

    @Override public String getNickname() { return nickname; }
}