package com.example.sira;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ReportsFragment extends Fragment {

    private RecyclerView rvReportsList;
    private ReportAdapter adapter;
    private TextView txtThreatCount;

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_reports,
                container,
                false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        rvReportsList = view.findViewById(R.id.rv_reports_list);
        txtThreatCount =
                view.findViewById(R.id.txt_threat_count);

        rvReportsList.setLayoutManager(
                new LinearLayoutManager(getContext())
        );

        loadReports();
    }

    @Override
    public void onResume() {
        super.onResume();

        loadReports();
    }

    private void loadReports() {

        List<String> targets =
                SpamTracker.getAllAgentConversationKeys(
                        requireContext()
                );

        // UPDATE THREAT COUNT TEXT
        int count = targets.size();

        if (count == 1) {

            txtThreatCount.setText(
                    count + " THREAT MARKER"
            );

        } else {

            txtThreatCount.setText(
                    count + " THREAT MARKERS"
            );
        }

        adapter = new ReportAdapter(
                requireContext(),
                targets
        );

        rvReportsList.setAdapter(adapter);
    }
}