package com.example.lab05_animation;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class EmployeeFragment extends Fragment {

    private static final String ARG_NAME = "name";
    private static final String ARG_POS = "pos";
    private static final String ARG_EMAIL = "email";
    private static final String ARG_BG = "bg";

    public static EmployeeFragment newInstance(String name, String pos, String email, String bgColor) {
        EmployeeFragment fragment = new EmployeeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_NAME, name);
        args.putString(ARG_POS, pos);
        args.putString(ARG_EMAIL, email);
        args.putString(ARG_BG, bgColor);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_employee, container, false);
        if (getArguments() != null) {
            view.findViewById(R.id.rootContainer)
                    .setBackgroundColor(Color.parseColor(getArguments().getString(ARG_BG)));
            ((TextView) view.findViewById(R.id.tvName)).setText(getArguments().getString(ARG_NAME));
            ((TextView) view.findViewById(R.id.tvPosition)).setText(getArguments().getString(ARG_POS));
            ((TextView) view.findViewById(R.id.tvEmail)).setText(getArguments().getString(ARG_EMAIL));
        }
        return view;
    }
}