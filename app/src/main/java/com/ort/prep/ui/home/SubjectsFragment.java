package com.ort.prep.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.ort.prep.R;
import com.ort.prep.ui.test.SubjectSelectActivity;

public class SubjectsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_subjects, container, false);
        view.findViewById(R.id.btnGoToSubjects).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), SubjectSelectActivity.class)));
        return view;
    }
}
