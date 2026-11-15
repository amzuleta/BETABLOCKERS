package com.example.betablockers;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;

public class ProfileFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        TextView tvHeader = view.findViewById(R.id.tv_profile_header);
        MaterialButton btnLogout = view.findViewById(R.id.btn_logout);

        SharedPreferences prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        String username = prefs.getString("username", "My Profile");

        if (tvHeader != null) {
            tvHeader.setText(username);
        }

        TextView tvStreak = view.findViewById(R.id.tv_profile_streak);
        View layoutStreak = (View) tvStreak.getParent();
        
        AppDatabase db = AppDatabase.getInstance(getContext());
        new Thread(() -> {
            User user = db.userDao().findByUsername(username);
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (user != null && user.streak > 0) {
                        layoutStreak.setVisibility(View.VISIBLE);
                        tvStreak.setText(String.valueOf(user.streak));
                    } else {
                        layoutStreak.setVisibility(View.GONE);
                    }
                });
            }
        }).start();

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                prefs.edit().clear().apply();
                Toast.makeText(getActivity(), "Logged out", Toast.LENGTH_SHORT).show();
                
                Intent intent = new Intent(getActivity(), WelcomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            });
        }

        return view;
    }
}
