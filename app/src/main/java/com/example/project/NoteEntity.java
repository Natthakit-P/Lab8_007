package com.example.project; // <-- ตรวจสอบ package name ให้ตรงกับของคุณ

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "notes")
public class NoteEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public String title;

    @NonNull
    public String type; // "text" หรือ "checklist"

    public String checklistItemsJson;
    public String content;

    public Date createdDate;

    // --- 1. เพิ่ม field นี้เข้ามา ---
    public String ownerName;

    // --- 2. แก้ไข Constructor ให้รับ ownerName เป็นตัวสุดท้าย ---
    public NoteEntity(@NonNull String title, @NonNull String type, String checklistItemsJson, String content, Date createdDate, String ownerName) {
        this.title = title;
        this.type = type;
        this.checklistItemsJson = checklistItemsJson;
        this.content = content;
        this.createdDate = createdDate;
        this.ownerName = ownerName; // <-- 3. กำหนดค่าให้ตัวแปรที่เพิ่มเข้ามา
    }
}