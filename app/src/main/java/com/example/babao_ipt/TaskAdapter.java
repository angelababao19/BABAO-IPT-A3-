package com.example.babao_ipt;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

// This is now a standard RecyclerView.Adapter, not a Firebase adapter.
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> taskList;

    // Listener for all interactions
    public interface OnTaskClickListener {
        void onTaskClick(Task task);
        void onTaskLongClick(Task task, View anchorView);
        void onTaskCheckChanged(Task task, boolean isChecked);
    }
    private OnTaskClickListener listener;

    public TaskAdapter(List<Task> taskList, OnTaskClickListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task currentTask = taskList.get(position);

        holder.tvTaskName.setText(currentTask.getName());
        holder.tvTaskDescription.setText(currentTask.getDescription());
        holder.tvTaskDeadline.setText("Due: " + currentTask.getDeadline());

        // Apply strikethrough effect
        if (currentTask.isCompleted()) {
            holder.tvTaskName.setPaintFlags(holder.tvTaskName.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvTaskName.setPaintFlags(holder.tvTaskName.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        // Safely set checkbox state
        holder.checkboxCompleted.setOnCheckedChangeListener(null);
        holder.checkboxCompleted.setChecked(currentTask.isCompleted());

        // Set listeners
        holder.itemView.setOnClickListener(v -> listener.onTaskClick(currentTask));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onTaskLongClick(currentTask, holder.itemView);
            return true;
        });
        holder.checkboxCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (buttonView.isPressed()) {
                listener.onTaskCheckChanged(currentTask, isChecked);
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    // ViewHolder class remains the same
    class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTaskName, tvTaskDescription, tvTaskDeadline;
        CheckBox checkboxCompleted;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTaskName = itemView.findViewById(R.id.tvTaskName);
            tvTaskDescription = itemView.findViewById(R.id.tvTaskDescription);
            tvTaskDeadline = itemView.findViewById(R.id.tvTaskDeadline);
            checkboxCompleted = itemView.findViewById(R.id.checkboxCompleted);
        }
    }
}
