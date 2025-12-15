package com.example.babao_ipt;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Dashboard extends AppCompatActivity {

    // UI Variables
    ImageButton btnLogout;
    FloatingActionButton fabAddTask;
    RecyclerView recyclerViewTasks;
    LinearLayout emptyStateLayout;
    TextView emptyStateSubtitle;
    SearchView searchView;
    TabLayout tabLayout;

    // Auth Variables
    FirebaseAuth mAuth;
    GoogleSignInClient mGoogleSignInClient;

    // LOCAL DATA SOURCE
    private final ArrayList<Task> allTasks = new ArrayList<>();
    private TaskAdapter adapter;
    private final List<Task> currentlyDisplayedTasks = new ArrayList<>();

    // State Variables
    private String currentFilter = "To Do";
    private String searchQuery = "";

    // The Launcher to get results back from TaskDetailActivity
    private ActivityResultLauncher<Intent> taskDetailResultLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() == null) {
            goToLogin();
            return;
        }

        initViews();
        configureGoogleSignIn();
        setupResultLauncher(); // Set up the launcher
        setupListeners();
        setupRecyclerView();
        filterAndDisplayTasks();
    }

    private void setupResultLauncher() {
        taskDetailResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();

                        // Check if we need to DELETE a task
                        String taskIdToDelete = data.getStringExtra("DELETE_TASK_ID");
                        if (taskIdToDelete != null) {
                            allTasks.removeIf(task -> Objects.equals(task.getTaskId(), taskIdToDelete));
                        }

                        // Check if we need to UPDATE a task
                        Task updatedTask = data.getParcelableExtra("UPDATED_TASK_OBJECT");
                        if (updatedTask != null) {
                            for (int i = 0; i < allTasks.size(); i++) {
                                if (Objects.equals(allTasks.get(i).getTaskId(), updatedTask.getTaskId())) {
                                    allTasks.set(i, updatedTask);
                                    break;
                                }
                            }
                        }

                        // After any change, refresh the entire list
                        filterAndDisplayTasks();
                    }
                }
        );
    }

    private void setupRecyclerView() {
        adapter = new TaskAdapter(currentlyDisplayedTasks, new TaskAdapter.OnTaskClickListener() {
            @Override
            public void onTaskClick(Task task) {
                // Now we use the launcher to start the activity
                Intent intent = new Intent(Dashboard.this, TaskDetailActivity.class);
                intent.putExtra("TASK_OBJECT", task);
                taskDetailResultLauncher.launch(intent);
            }

            @Override
            public void onTaskLongClick(Task task, View anchorView) {
                showOptionsMenu(task, anchorView);
            }

            @Override
            public void onTaskCheckChanged(Task task, boolean isChecked) {
                task.setCompleted(isChecked);
                filterAndDisplayTasks();
            }
        });
        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewTasks.setAdapter(adapter);
    }

    private void filterAndDisplayTasks() {
        List<Task> filteredTasks = new ArrayList<>();
        for (Task task : allTasks) {
            boolean matchesFilter = (currentFilter.equals("Completed") && task.isCompleted()) || (currentFilter.equals("To Do") && !task.isCompleted());
            if (matchesFilter) {
                filteredTasks.add(task);
            }
        }

        List<Task> searchedTasks = new ArrayList<>();
        if (searchQuery.isEmpty()) {
            searchedTasks.addAll(filteredTasks);
        } else {
            for (Task task : filteredTasks) {
                if (task.getName().toLowerCase().contains(searchQuery.toLowerCase())) {
                    searchedTasks.add(task);
                }
            }
        }
        Collections.sort(searchedTasks, (o1, o2) -> Long.compare(o2.getPinPriority(), o1.getPinPriority()));

        currentlyDisplayedTasks.clear();
        currentlyDisplayedTasks.addAll(searchedTasks);
        adapter.notifyDataSetChanged();
        checkEmptyState();
    }

    private void checkEmptyState() {
        boolean isEmpty = currentlyDisplayedTasks.isEmpty();
        findViewById(R.id.progressBarDashboard).setVisibility(View.GONE);
        emptyStateLayout.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerViewTasks.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        if (isEmpty) {
            if (!searchQuery.isEmpty()) {
                emptyStateSubtitle.setText("No tasks found for '" + searchQuery + "'");
            } else if (currentFilter.equals("Completed")) {
                emptyStateSubtitle.setText("No completed tasks yet.");
            } else {
                emptyStateSubtitle.setText("No pending tasks. Add one!");
            }
        }
    }

    private void setupListeners() {
        btnLogout.setOnClickListener(v -> showLogoutDialog());
        findViewById(R.id.btnCreateTask).setOnClickListener(v -> showAddTaskDialog(null));
        fabAddTask.setOnClickListener(v -> showAddTaskDialog(null));
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentFilter = tab.getText().toString();
                filterAndDisplayTasks();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String query) { return false; }
            @Override public boolean onQueryTextChange(String newText) {
                searchQuery = newText;
                filterAndDisplayTasks();
                return true;
            }
        });
    }

    private void showAddTaskDialog(final Task taskToEdit) {
        final AlertDialog dialog = new AlertDialog.Builder(this).create();
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null);
        final EditText etTaskName = dialogView.findViewById(R.id.etTaskName);
        final EditText etTaskDescription = dialogView.findViewById(R.id.etTaskDescription);
        final EditText etTaskDeadline = dialogView.findViewById(R.id.etTaskDeadline);
        final Button btnDialogCancel = dialogView.findViewById(R.id.btnDialogCancel);
        final Button btnDialogSave = dialogView.findViewById(R.id.btnDialogSave);
        final boolean isEditing = (taskToEdit != null);
        if (isEditing) {
            etTaskName.setText(taskToEdit.getName());
            etTaskDescription.setText(taskToEdit.getDescription());
            etTaskDeadline.setText(taskToEdit.getDeadline());
        }
        etTaskDeadline.setOnClickListener(v -> {
            final Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, R.style.CustomDatePickerDialogTheme,
                    (view, year, month, day) -> etTaskDeadline.setText(year + "-" + (month + 1) + "-" + day),
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });
        btnDialogSave.setOnClickListener(v -> {
            String name = etTaskName.getText().toString().trim();
            String description = etTaskDescription.getText().toString().trim();
            String deadline = etTaskDeadline.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Task name cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            if (isEditing) {
                taskToEdit.setName(name);
                taskToEdit.setDescription(description);
                taskToEdit.setDeadline(deadline);
                Toast.makeText(this, "Task updated!", Toast.LENGTH_SHORT).show();
            } else {
                FirebaseUser user = mAuth.getCurrentUser();
                Task newTask = new Task(name, description, deadline, user != null ? user.getUid() : "local_user");
                newTask.setTaskId(UUID.randomUUID().toString());
                allTasks.add(newTask);
                Toast.makeText(this, "Task added!", Toast.LENGTH_SHORT).show();
            }
            filterAndDisplayTasks();
            dialog.dismiss();
        });
        btnDialogCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.setView(dialogView);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        dialog.show();
    }

    private void showOptionsMenu(Task task, View anchorView) {
        PopupMenu popup = new PopupMenu(this, anchorView);
        popup.inflate(R.menu.task_options_menu);
        if (task.isPinned()) {
            popup.getMenu().findItem(R.id.menu_pin).setTitle("Unpin");
        }
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.menu_pin) {
                task.setPinned(!task.isPinned());
                task.setPinPriority(task.isPinned() ? System.currentTimeMillis() : 0);
                filterAndDisplayTasks();
                return true;
            } else if (itemId == R.id.menu_edit) {
                showAddTaskDialog(task);
                return true;
            } else if (itemId == R.id.menu_delete) {
                showDeleteDialog(task);
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void showDeleteDialog(Task taskToDelete) {
        final AlertDialog dialog = new AlertDialog.Builder(this).create();
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_delete, null);
        Button btnYes = dialogView.findViewById(R.id.btnDialogYesDelete);
        Button btnNo = dialogView.findViewById(R.id.btnDialogNoDelete);
        btnYes.setOnClickListener(v -> {
            allTasks.remove(taskToDelete);
            filterAndDisplayTasks();
            Toast.makeText(Dashboard.this, "Task moved to trash", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        btnNo.setOnClickListener(v -> dialog.dismiss());
        dialog.setView(dialogView);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        dialog.show();
    }

    private void initViews() {
        btnLogout = findViewById(R.id.btnLogout);
        fabAddTask = findViewById(R.id.fabAddTask);
        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        emptyStateSubtitle = findViewById(R.id.emptyStateSubtitle);
        searchView = findViewById(R.id.searchView);
        tabLayout = findViewById(R.id.tabLayout);
    }

    private void configureGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail().build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    private void showLogoutDialog() {
        final AlertDialog dialog = new AlertDialog.Builder(this).create();
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_logout, null);
        Button btnYes = dialogView.findViewById(R.id.btnDialogYes);
        Button btnNo = dialogView.findViewById(R.id.btnDialogNo);
        btnYes.setOnClickListener(v -> {
            mAuth.signOut();
            mGoogleSignInClient.signOut();
            goToLogin();
        });
        btnNo.setOnClickListener(v -> dialog.dismiss());
        dialog.setView(dialogView);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        dialog.show();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginPage.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
