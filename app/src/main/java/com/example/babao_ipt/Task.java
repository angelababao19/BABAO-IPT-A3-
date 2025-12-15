package com.example.babao_ipt;

import android.os.Parcel;
import android.os.Parcelable;

public class Task implements Parcelable {

    private String taskId;
    private String name;
    private String description;    private String deadline;
    private String userId;
    private boolean completed = false;
    private boolean pinned = false;
    private long pinPriority = 0;

    // Public empty constructor
    public Task() {
    }

    // Main constructor
    public Task(String name, String description, String deadline, String userId) {
        this.name = name;
        this.description = description;
        this.deadline = deadline;
        this.userId = userId;
    }

    // --- Parcelable Implementation (Allows passing Task objects between activities) ---
    protected Task(Parcel in) {
        taskId = in.readString();
        name = in.readString();
        description = in.readString();
        deadline = in.readString();
        userId = in.readString();
        completed = in.readByte() != 0;
        pinned = in.readByte() != 0;
        pinPriority = in.readLong();
    }

    public static final Creator<Task> CREATOR = new Creator<Task>() {
        @Override
        public Task createFromParcel(Parcel in) {
            return new Task(in);
        }

        @Override
        public Task[] newArray(int size) {
            return new Task[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(taskId);
        dest.writeString(name);
        dest.writeString(description);
        dest.writeString(deadline);
        dest.writeString(userId);
        dest.writeByte((byte) (completed ? 1 : 0));
        dest.writeByte((byte) (pinned ? 1 : 0));
        dest.writeLong(pinPriority);
    }
    // --- End of Parcelable Implementation ---

    // --- Getters and Setters ---
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public boolean isPinned() { return pinned; }
    public void setPinned(boolean pinned) { this.pinned = pinned; }
    public long getPinPriority() { return pinPriority; }
    public void setPinPriority(long pinPriority) { this.pinPriority = pinPriority; }
}
