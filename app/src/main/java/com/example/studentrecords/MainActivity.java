package com.example.studentrecords;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    // Firebase Realtime Database reference
    private DatabaseReference studentsRef;

    private EditText etRegNo, etName, etCourse, etYear;
    private TextView tvOutput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Handle system bars
        View root = findViewById(R.id.main);

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );

            v.setPadding(
                    bars.left,
                    bars.top,
                    bars.right,
                    bars.bottom
            );

            return insets;
        });

        // Initialize Realtime Database
        studentsRef = FirebaseDatabase.getInstance().getReference("students");

        // Connect XML components
        etRegNo = findViewById(R.id.etRegNo);
        etName = findViewById(R.id.etName);
        etCourse = findViewById(R.id.etCourse);
        etYear = findViewById(R.id.etYear);
        tvOutput = findViewById(R.id.tvOutput);

        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnRead = findViewById(R.id.btnRead);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);

        // Button actions
        btnAdd.setOnClickListener(v -> addStudent());
        btnRead.setOnClickListener(v -> readStudent());
        btnUpdate.setOnClickListener(v -> updateStudent());
        btnDelete.setOnClickListener(v -> deleteStudent());
    }

    @Override
    protected void onStart() {
        super.onStart();
        listenToAllStudents();
    }

    // CREATE: Add a student
    private void addStudent() {

        Student student = studentFromForm();

        if (student == null) return;

        DatabaseReference doc = studentsRef.child(student.getRegNo());

        doc.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    toast(student.getRegNo() + " already exists. Use Update.");
                    return;
                }

                doc.setValue(student)
                        .addOnSuccessListener(unused -> {
                            toast("Student added successfully");
                            clearForm();
                        })
                        .addOnFailureListener(e -> toast("Add failed: " + e.getMessage()));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                toast("Add failed: " + error.getMessage());
            }
        });
    }

    // READ: Find one student
    private void readStudent() {

        String regNo = regNoOrNull();

        if (regNo == null) return;

        studentsRef.child(regNo).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Student s = snapshot.getValue(Student.class);
                    if (s != null) {
                        etName.setText(s.getName());
                        etCourse.setText(s.getCourse());
                        etYear.setText(String.valueOf(s.getYear()));
                        toast("Student found");
                    }
                } else {
                    toast("No student with number " + regNo);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                toast("Read failed: " + error.getMessage());
            }
        });
    }

    // READ: Display all students in real time
    private void listenToAllStudents() {

        studentsRef.orderByChild("regNo")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        if (!snapshot.exists()) {
                            tvOutput.setText("No students yet.");
                            return;
                        }

                        StringBuilder sb = new StringBuilder();

                        for (DataSnapshot child : snapshot.getChildren()) {
                            Student s = child.getValue(Student.class);
                            if (s != null) {
                                sb.append(s.getRegNo()).append("  ")
                                        .append(s.getName()).append("  ")
                                        .append(s.getCourse()).append("  Yr ")
                                        .append(s.getYear()).append("\n");
                            }
                        }

                        if (sb.length() == 0) {
                            tvOutput.setText("No students yet.");
                        } else {
                            tvOutput.setText(sb.toString());
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        tvOutput.setText("Could not load students: " + error.getMessage());
                    }
                });
    }

    // UPDATE: Update student details
    private void updateStudent() {

        Student student = studentFromForm();

        if (student == null) return;

        DatabaseReference doc = studentsRef.child(student.getRegNo());

        doc.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    toast("Student " + student.getRegNo() + " does not exist. Use Add.");
                    return;
                }

                doc.setValue(student)
                        .addOnSuccessListener(unused -> {
                            toast("Student " + student.getRegNo() + " updated");
                            clearForm();
                        })
                        .addOnFailureListener(e -> toast("Update failed: " + e.getMessage()));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                toast("Update failed: " + error.getMessage());
            }
        });
    }

    // DELETE: Delete a student
    private void deleteStudent() {

        String regNo = regNoOrNull();

        if (regNo == null) return;

        new AlertDialog.Builder(this)
                .setTitle("Delete student " + regNo + "?")
                .setMessage("This cannot be undone.")

                .setPositiveButton("Delete", (dialog, which) -> {

                    DatabaseReference doc = studentsRef.child(regNo);

                    doc.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (!snapshot.exists()) {
                                toast("No student with number " + regNo);
                                return;
                            }

                            doc.removeValue()
                                    .addOnSuccessListener(unused -> {
                                        toast("Student " + regNo + " deleted");
                                        clearForm();
                                    })
                                    .addOnFailureListener(e -> toast("Delete failed: " + e.getMessage()));
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            toast("Delete failed: " + error.getMessage());
                        }
                    });

                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // HELPER: Validate registration number
    private String regNoOrNull() {

        String regNo = etRegNo.getText()
                .toString().trim();

        if (regNo.isEmpty()) {
            etRegNo.setError("Required");
            return null;
        }

        if (regNo.contains("/")) {
            etRegNo.setError("Use - instead of /");
            return null;
        }

        return regNo;
    }

    // HELPER: Get and validate form details
    private Student studentFromForm() {

        String regNo = regNoOrNull();

        if (regNo == null) return null;

        String name = etName.getText()
                .toString().trim();

        String course = etCourse.getText()
                .toString().trim();

        int year;

        try {
            year = Integer.parseInt(
                    etYear.getText().toString().trim()
            );
        } catch (NumberFormatException ex) {
            year = 0;
        }

        if (name.isEmpty()) {
            etName.setError("Required");
            return null;
        }

        if (course.isEmpty()) {
            etCourse.setError("Required");
            return null;
        }

        if (year < 1 || year > 6) {
            etYear.setError("Enter 1 to 6");
            return null;
        }

        return new Student(regNo, name, course, year);
    }

    // HELPER: Clear input fields
    private void clearForm() {

        etRegNo.setText("");
        etName.setText("");
        etCourse.setText("");
        etYear.setText("");
    }

    // HELPER: Display messages
    private void toast(String msg) {

        Toast.makeText(
                this,
                msg,
                Toast.LENGTH_SHORT
        ).show();
    }
}
