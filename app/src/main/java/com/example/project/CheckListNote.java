package com.example.project; // <-- ตรวจสอบ package name ให้ตรงกับของคุณ

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CheckListNote extends Note {
    private List<String> items;

    public CheckListNote(String title, Date createdDate, List<String> items, User owner) {
        super(title, createdDate, owner);
        this.items = items;
    }

    // --- เพิ่มเมธอดนี้เข้าไป ---
    public List<String> getItems() {
        return items;
    }

    public void setItems(List<String> items) {
        this.items = items;
    }

    @Override
    public String display() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String formattedDate = sdf.format(createdDate);

        StringBuilder sb = new StringBuilder();
        sb.append(title).append(" (Owner: ").append(owner.getFullName()).append(", ").append(formattedDate).append(")\n");
        for (String item : items) {
            sb.append("- ").append(item).append("\n");
        }
        return sb.toString();
    }
}