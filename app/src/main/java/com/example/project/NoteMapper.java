package com.example.project;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.List;

public class NoteMapper {

    static Gson gson = new Gson();

    // แปลงจาก Object ของคุณ ไปเป็น Entity เพื่อลงฐานข้อมูล
    public static NoteEntity toEntity(Note note) {
        String ownerName = note.getOwner().getFullName();

        if (note instanceof TextNote) {
            return new NoteEntity(note.title, "text", null, ((TextNote) note).getTextContent(), note.createdDate, ownerName);
        } else if (note instanceof CheckListNote) {
            String jsonItems = gson.toJson(((CheckListNote) note).getItems());
            return new NoteEntity(note.title, "checklist", jsonItems, null, note.createdDate, ownerName);
        }
        return null;
    }

    // แปลงจาก Entity ที่อ่านจากฐานข้อมูล กลับมาเป็น Object ที่คุณใช้
    public static Note fromEntity(NoteEntity entity) {
        User owner = new GeneralUser(entity.ownerName, "N/A", 0, "N/A");

        if (entity.type.equals("text")) {
            return new TextNote(entity.title, entity.createdDate, entity.content, owner);
        } else if (entity.type.equals("checklist")) {
            List<String> items = gson.fromJson(entity.checklistItemsJson, new TypeToken<List<String>>(){}.getType());
            return new CheckListNote(entity.title, entity.createdDate, items, owner);
        }
        return null;
    }
}