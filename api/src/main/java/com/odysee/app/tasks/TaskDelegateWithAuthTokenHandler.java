package com.odysee.app.tasks;

public abstract class TaskDelegateWithAuthTokenHandler<Params, Progress, Result> extends TaskDelegate<Params, Progress, Result> {
    protected final AuthTokenHandler authTokenHandler;

    public TaskDelegateWithAuthTokenHandler(AuthTokenHandler authTokenHandler) {
        this.authTokenHandler = authTokenHandler;
    }
}
