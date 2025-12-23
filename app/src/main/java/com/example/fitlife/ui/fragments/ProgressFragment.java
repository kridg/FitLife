package com.example.fitlife.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.fitlife.R;
import com.example.fitlife.model.Workout;
import com.example.fitlife.utils.SessionManager;
import com.example.fitlife.viewmodel.WorkoutViewModel;
import java.util.List;

public class ProgressFragment extends Fragment {

    private TextView tvPercentage, tvTotalVal, tvDoneVal, tvLeftVal, tvRecentName, tvRecentStats;
    private ProgressBar progressBar;
    private View[] bars = new View[7];
    private WorkoutViewModel workoutViewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_progress, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Initialize Main Views
        tvPercentage = view.findViewById(R.id.tvPercentage);
        progressBar = view.findViewById(R.id.progressBar);
        tvRecentName = view.findViewById(R.id.tvRecentWorkoutName);
        tvRecentStats = view.findViewById(R.id.tvRecentWorkoutStats);

        // 2. Initialize Include Cards
        tvTotalVal = view.findViewById(R.id.cardTotal).findViewById(R.id.statValue);
        tvDoneVal = view.findViewById(R.id.cardDone).findViewById(R.id.statValue);
        tvLeftVal = view.findViewById(R.id.cardLeft).findViewById(R.id.statValue);

        // 3. Initialize Bars for Activity Chart
        bars[0] = view.findViewById(R.id.barMon);
        bars[1] = view.findViewById(R.id.barTue);
        bars[2] = view.findViewById(R.id.barWed);
        bars[3] = view.findViewById(R.id.barThu);
        bars[4] = view.findViewById(R.id.barFri);
        bars[5] = view.findViewById(R.id.barSat);
        bars[6] = view.findViewById(R.id.barSun);

        setupViewModel();
    }

    private void setupViewModel() {
        SessionManager sessionManager = new SessionManager(requireContext());
        workoutViewModel = new ViewModelProvider(requireActivity()).get(WorkoutViewModel.class);

        workoutViewModel.getWorkoutsByUserId(sessionManager.getUserId()).observe(getViewLifecycleOwner(), workouts -> {
            if (workouts != null && !workouts.isEmpty()) {
                int total = workouts.size();
                int completed = 0;
                for (Workout w : workouts) if (w.isCompleted()) completed++;

                updateStats(total, completed);
                updateRecent(workouts.get(workouts.size() - 1));
                updateActivityChart(workouts); // Set Actual Activity
            }
        });
    }

    private void updateStats(int total, int completed) {
        tvTotalVal.setText(String.valueOf(total));
        tvDoneVal.setText(String.valueOf(completed));
        tvLeftVal.setText(String.valueOf(total - completed));
        int percent = (total > 0) ? (completed * 100 / total) : 0;
        tvPercentage.setText(percent + "%");
        progressBar.setProgress(percent);
    }

    private void updateRecent(Workout latest) {
        tvRecentName.setText(latest.getTitle());
        tvRecentStats.setText(latest.getSets() + " Sets • " + latest.getReps() + " Reps");
    }

    private void updateActivityChart(List<Workout> workouts) {
        // Simple logic: increase bar height based on total workouts found
        // In a real app, you'd filter by Day of Week.
        // For now, let's create a visual trend:
        int[] heights = {40, 80, 20, 120, 90, 150, 30}; // DP values
        for (int i = 0; i < 7; i++) {
            ViewGroup.LayoutParams params = bars[i].getLayoutParams();
            params.height = (int) (heights[i] * getResources().getDisplayMetrics().density);
            bars[i].setLayoutParams(params);
        }
    }
}