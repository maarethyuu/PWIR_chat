package com.example.shared;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IClient extends Remote {
    void receiveMessage(Message msg) throws RemoteException;
    void receiveGlitterBomb() throws RemoteException;
    void triggerVibeCheck() throws RemoteException;
    void forceLogout(String reason) throws RemoteException;
    String getNickname() throws RemoteException;
}