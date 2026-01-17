package com.example.shared;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IServer extends Remote {
    void register(IClient client) throws RemoteException;
    void unregister(String nickname) throws RemoteException;
    void broadcastGossip(String nickname, String text) throws RemoteException;
    void sendSecret(String nickname, String text) throws RemoteException;
    void sendGlitterBomb(String targetNickname) throws RemoteException;
    void activateMainCharacter(String nickname) throws RemoteException;
    List<String> getActiveUsers() throws RemoteException;
    void setMercuryRetrograde(boolean active) throws RemoteException;
    void setGenZTranslator(boolean active) throws RemoteException;
    void startVibeCheck() throws RemoteException;
    void respondVibeCheck(String nickname) throws RemoteException;
    void sendPinkSlip(String targetNickname) throws RemoteException;
}