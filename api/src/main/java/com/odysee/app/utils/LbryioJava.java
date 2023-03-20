package com.odysee.app.utils;

public class LbryioJava extends Lbryio {
    private static LbryioJava instance;

    public static synchronized LbryioJava getInstance() {
        if (instance == null) {
            instance = new LbryioJava();
        }
        return instance;
    }

    @Override
    protected String getAuthTokenFromAccount() {
        return null;
    }

    @Override
    protected void broadcastAuthTokenGenerated() {

    }
}
