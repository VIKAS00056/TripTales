package com.example.triptales.models;

import java.io.Serializable;

public class PackingItem implements Serializable {

    private String title;
    private boolean isChecked;
    private boolean isCustom;

    public PackingItem() {}

    public PackingItem(String title, boolean isChecked, boolean isCustom) {
        this.title = title;
        this.isChecked = isChecked;
        this.isCustom = isCustom;
    }

    public String getTitle() {
        return title != null ? title : "";
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean checked) {
        isChecked = checked;
    }

    public boolean isCustom() {
        return isCustom;
    }

    public void setCustom(boolean custom) {
        isCustom = custom;
    }
}
