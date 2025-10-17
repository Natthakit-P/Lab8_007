package com.example.project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddNoteActivity extends AppCompatActivity {

    // --- UI Elements ---
    EditText titleText, contentText, etUsername;
    RadioGroup radioGroup;
    Button addNoteButton, homeButton;
    TextView showNote;

    // --- Database Element ---
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_note);

        // --- สร้าง instance ของ Database ---
        db = AppDatabase.getInstance(getApplicationContext());

        initializeViews();

        addNoteButton.setOnClickListener(v -> saveNoteToDatabase());

        homeButton.setOnClickListener(v -> {
            Intent home = new Intent(getApplicationContext(), MainActivity.class);
            startActivity(home);
        });
    }

    private void initializeViews() {
        titleText = findViewById(R.id.editTextText);
        contentText = findViewById(R.id.editTextTextMultiLine);
        radioGroup = findViewById(R.id.radioGroup);
        etUsername = findViewById(R.id.etUsername);
        addNoteButton = findViewById(R.id.button4);
        homeButton = findViewById(R.id.button5);
        showNote = findViewById(R.id.textView4);
    }

    private void saveNoteToDatabase() {
        String username = etUsername.getText().toString().trim();
        String title = titleText.getText().toString().trim();
        String content = contentText.getText().toString().trim();
        int selectedRadioButtonId = radioGroup.getCheckedRadioButtonId();

        if (username.isEmpty() || title.isEmpty() || content.isEmpty()) {
            Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบทุกช่อง", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = new GeneralUser(username, "Not specified", 0, "Default");
        Note newNote; // ประกาศ newNote ไว้นอก if

        if (selectedRadioButtonId == R.id.radioButton4) { // TextNote
            newNote = new TextNote(title, new Date(), content, user);
        } else if (selectedRadioButtonId == R.id.radioButton5) { // CheckListNote
            List<String> items = new ArrayList<>(Arrays.asList(content.split("\\s*\\n\\s*")));
            newNote = new CheckListNote(title, new Date(), items, user);
        } else {
            Toast.makeText(this, "กรุณาเลือกประเภทของโน้ต", Toast.LENGTH_SHORT).show();
            return;
        }

        NoteEntity noteEntity = NoteMapper.toEntity(newNote);
        if (noteEntity == null) return;

        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            db.noteDao().insert(noteEntity);

            // กลับมาที่ UI Thread เพื่อแสดงผล
            runOnUiThread(() -> {


                // --- จุดที่แก้ไข ---
                // เปลี่ยนจาก "บันทึกสำเร็จ!" กลับไปเป็นการเรียกใช้ display()
                showNote.setText(newNote.display());

                // ล้างค่าในช่องกรอกข้อมูล (เหมือนเดิม)
                etUsername.setText("");
                titleText.setText("");
                contentText.setText("");
            });
        });
    }
}