package com.example.project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class BrowseNote extends AppCompatActivity {

    Button home_button;
    EditText nameEditText;
    Button searchButton;
    ProgressBar progressBar;
    TextView resultTextView,showNoteFromAPI;

    // --- Database Element ---
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse_note);

        // --- สร้าง instance ของ Database ---
        db = AppDatabase.getInstance(getApplicationContext());

        // --- เชื่อม UI ---
        initializeViews();

        home_button.setOnClickListener(v -> {
            Intent Home_2 = new Intent(getApplicationContext(), MainActivity.class);
            startActivity(Home_2);
        });

        // --- เมื่อกดปุ่ม Search ให้โหลดข้อมูล ---
        searchButton.setOnClickListener(v -> loadNotesFromDb());

        // --- โหลดข้อมูลทั้งหมดทันทีเมื่อเปิดหน้านี้ ---
        loadNotesFromDb();
    }

    private void initializeViews() {
        home_button = findViewById(R.id.home2);
        nameEditText = findViewById(R.id.name_edit_text);
        searchButton = findViewById(R.id.search_button);
        progressBar = findViewById(R.id.progress_bar);
        resultTextView = findViewById(R.id.result_text_view);
        showNoteFromAPI = findViewById(R.id.textView5);
    }

    /**
     * เมธอดสำหรับโหลดข้อมูลจากฐานข้อมูลมาแสดงผล
     */
    private void loadNotesFromDb() {
        progressBar.setVisibility(View.VISIBLE);
        resultTextView.setVisibility(View.GONE);

        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            String query = nameEditText.getText().toString().trim();
            List<NoteEntity> noteEntities;

            if (query.isEmpty()) {
                // ถ้าช่องค้นหาว่าง ให้ดึงโน้ตทั้งหมด
                noteEntities = db.noteDao().getAll();
            } else {
                // ถ้ามีข้อความ ให้ดึงเฉพาะโน้ตที่ตรงกับชื่อเจ้าของ
                noteEntities = db.noteDao().searchByOwnerName("%" + query + "%");
            }

            List<Note> notes = new ArrayList<>();
            for (NoteEntity entity : noteEntities) {
                notes.add(NoteMapper.fromEntity(entity));
            }

            StringBuilder displayText = new StringBuilder();
            if (notes.isEmpty()) {
                displayText.append("Not found!!");
            } else {
                for (Note note : notes) {
                    displayText.append(note.display());
                    displayText.append("\n--------------------\n");
                }
            }

            runOnUiThread(() -> {
                progressBar.setVisibility(View.GONE);
                resultTextView.setText(displayText.toString());
                resultTextView.setVisibility(View.VISIBLE);
            });
        });

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://jsonplaceholder.typicode.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService apiService = retrofit.create(ApiService.class);
        Call<List<TextNote>> call = apiService.getTextNote();

        call.enqueue(new Callback<List<TextNote>>() {
            @Override
            public void onResponse(Call<List<TextNote>> call, Response<List<TextNote>> response) {
                if (!response.isSuccessful()) {
                    showNoteFromAPI.setText("Error Code: " + response.code());
                    return;
                }

                List<TextNote> notes = response.body();
                StringBuilder builder = new StringBuilder();
                for (TextNote n : notes) {
                    builder.append("Title: ").append(n.getTitle()).append("\n")
                            .append("Body: ").append(n.getTextContent()).append("\n\n");
                }
                showNoteFromAPI.setText(builder.toString());
            }

            @Override
            public void onFailure(Call<List<TextNote>> call, Throwable t) {
                showNoteFromAPI.setText("Failed: " + t.getMessage());
            }

        });

    }
}