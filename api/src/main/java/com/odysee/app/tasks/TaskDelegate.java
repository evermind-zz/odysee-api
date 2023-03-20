package com.odysee.app.tasks;

public abstract class TaskDelegate<Params, Progress, Result> {

    protected TaskDelegate() {
    }

    public void onPreExecute() {
    }

    public abstract Result doInBackground(Params... params);

    public void onProgressUpdate(Progress... progress) {

    }

    public void onPostExecute(Result result) {

    }

}