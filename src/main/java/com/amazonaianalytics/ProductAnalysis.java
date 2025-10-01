package com.amazonaianalytics;

public class ProductAnalysis {
    private String info;

    private boolean isDone;

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }

    public ProductAnalysis() {
        this.info = "";
        this.isDone = false;
    }

    public void addInfo(String info) {
        setInfo(this.info.concat(info));
    }

    public boolean isDone() {
        return isDone;
    }

    public void setDone(boolean done) {
        isDone = done;
    }
}
