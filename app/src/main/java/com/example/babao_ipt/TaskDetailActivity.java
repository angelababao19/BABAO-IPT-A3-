package com.example.babao_ipt;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback; // **NEW, REQUIRED IMPORT**
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class TaskDetailActivity extends AppCompatActivity {

    private EditText etDetailTaskName, etDetailDescription;
    private TextView tvDetailDeadline;
    private ImageButton btnDetailBack, btnDetailSave;
    private Button btnDetailEdit, btnDetailDelete;
    private CheckBox checkboxDetailCompleted;

    private Task currentTask;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        initViews();

        currentTask = getIntent().getParcelableExtra("TASK_OBJECT");

        if (currentTask == null) {
            Toast.makeText(this, "Error: Could not load task.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupListeners();
        toggleEditMode(false);
        updateUi();

        // --- THIS IS THE FIX: Replace the old onBackPressed() method ---
        OnBackPressedCallback callback = new OnBackPressedCallback(true /* enabled by default */) {
            @Override
            public void handleOnBackPressed() {
                if (isEditMode) {
                    toggleEditMode(false);
                    updateUi(); // Revert any unsaved changes
                } else {
                    // When not in edit mode, send the final state of the task back
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("UPDATED_TASK_OBJECT", currentTask);
                    setResult(RESULT_OK, resultIntent);
                    // Disable this callback and call the default back pressed behavior
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
        // --- END OF FIX ---
    }

    // The old onBackPressed() method has been REMOVED.

    private void initViews() {
        etDetailTaskName = findViewById(R.id.etDetailTaskName);
        etDetailDescription = findViewById(R.id.etDetailDescription);
        tvDetailDeadline = findViewById(R.id.tvDetailDeadline);
        btnDetailBack = findViewById(R.id.btnDetailBack);
        btnDetailSave = findViewById(R.id.btnDetailSave);
        btnDetailEdit = findViewById(R.id.btnDetailEdit);
        btnDetailDelete = findViewById(R.id.btnDetailDelete);
        checkboxDetailCompleted = findViewById(R.id.checkboxDetailCompleted);
    }

    private void setupListeners() {
        // The UI back button now triggers the new callback logic
        btnDetailBack.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        btnDetailDelete.setOnClickListener(v -> showDeleteConfirmationDialog());
        btnDetailEdit.setOnClickListener(v -> toggleEditMode(true));
        btnDetailSave.setOnClickListener(v -> saveTaskChanges());

        tvDetailDeadline.setOnClickListener(v -> {
            if (isEditMode) {
                showDatePicker();
            }
        });

        checkboxDetailCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (buttonView.isPressed()) {
                currentTask.setCompleted(isChecked);
                Toast.makeText(this, isChecked ? "Task marked as complete!" : "Task marked as to-do.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUi() {
        if (currentTask == null) return;
        etDetailTaskName.setText(currentTask.getName());
        etDetailDescription.setText(currentTask.getDescription());
        tvDetailDeadline.setText("Due: " + currentTask.getDeadline());
        checkboxDetailCompleted.setChecked(currentTask.isCompleted());
    }

    private void toggleEditMode(boolean enableEdit) {
        isEditMode = enableEdit;
        etDetailTaskName.setFocusable(enableEdit);
        etDetailTaskName.setFocusableInTouchMode(enableEdit);
        etDetailDescription.setFocusable(enableEdit);
        etDetailDescription.setFocusableInTouchMode(enableEdit);

        btnDetailEdit.setVisibility(enableEdit ? View.GONE : View.VISIBLE);
        btnDetailDelete.setVisibility(enableEdit ? View.GONE : View.VISIBLE);
        btnDetailSave.setVisibility(enableEdit ? View.VISIBLE : View.GONE);

        if (enableEdit) {
            etDetailTaskName.requestFocus();
            etDetailTaskName.setSelection(etDetailTaskName.length());
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(etDetailTaskName, InputMethodManager.SHOW_IMPLICIT);
            }
        } else {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(etDetailTaskName.getWindowToken(), 0);
            }
        }
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, R.style.CustomDatePickerDialogTheme,
                (view, year, month, day) -> {
                    String selectedDate = year + "-" + (month + 1) + "-" + day;
                    tvDetailDeadline.setText("Due: " + selectedDate);
                },
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveTaskChanges() {
        if (currentTask == null) return;
        currentTask.setName(etDetailTaskName.getText().toString().trim());
        currentTask.setDescription(etDetailDescription.getText().toString().trim());
        String deadlineText = tvDetailDeadline.getText().toString().replace("Due: ", "");
        currentTask.setDeadline(deadlineText);

        Toast.makeText(this, "Task updated!", Toast.LENGTH_SHORT).show();
        toggleEditMode(false);
    }

    private void showDeleteConfirmationDialog() {
        final AlertDialog dialog = new AlertDialog.Builder(this).create();
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_delete, null);
        Button btnYes = dialogView.findViewById(R.id.btnDialogYesDelete);
        Button btnNo = dialogView.findViewById(R.id.btnDialogNoDelete);

        btnYes.setOnClickListener(v -> {
            // Set a result to tell the Dashboard to delete this task
            Intent resultIntent = new Intent();
            resultIntent.putExtra("DELETE_TASK_ID", currentTask.getTaskId());
            setResult(RESULT_OK, resultIntent);
            Toast.makeText(TaskDetailActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
            finish(); // Close the activity
        });

        btnNo.setOnClickListener(v -> dialog.dismiss());
        dialog.setView(dialogView);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        dialog.show();
    }
}
