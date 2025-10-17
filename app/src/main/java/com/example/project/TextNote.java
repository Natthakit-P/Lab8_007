package com.example.project; // <-- ตรวจสอบ package name ให้ตรงกับของคุณ

import com.google.gson.annotations.SerializedName;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TextNote extends Note {
    @SerializedName("body")

    private String textContent;

    public TextNote(String title, Date createDate, String textContent, User owner) {
        super(title, createDate, owner);
        this.textContent = textContent;
    }


    public String getTextContent() {
        return textContent;
    }

    public void setTextContent(String textContent) {
        this.textContent = textContent;
    }

    @Override
    public String display() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        String formattedDate = sdf.format(createdDate);
        return String.format("Title: %s\nContent: %s\nOwner: %s (%s)", title, textContent, owner.getFullName(), formattedDate);
    }
}