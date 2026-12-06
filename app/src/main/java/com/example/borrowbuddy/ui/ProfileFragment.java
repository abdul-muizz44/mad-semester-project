package com.example.borrowbuddy.ui;


import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.borrowbuddy.BookingActivity;
import com.example.borrowbuddy.LoginActivity;
import com.example.borrowbuddy.R;
import com.example.borrowbuddy.SessionManager;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * MODULE 3 — User Profile
 * Shows the user's name, email and phone, allows a profile picture,
 * editing of personal information, and logout.
 */
public class ProfileFragment extends Fragment {

    private SessionManager session;
    private ShapeableImageView ivPhoto;

    private TextView tvName, tvEmail, tvInfoName, tvInfoEmail, tvInfoPhone;
    private TextInputEditText etEditName, etEditPhone;

    // Gallery picker for the profile picture
    private final ActivityResultLauncher<String> pickPhoto =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    ivPhoto.setImageURI(uri);
                    session.savePhotoUri(uri.toString());
                    Toast.makeText(requireContext(), "Profile picture updated", Toast.LENGTH_SHORT).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        session = new SessionManager(requireContext());

        ivPhoto = view.findViewById(R.id.ivProfilePhoto);
        tvName = view.findViewById(R.id.tvProfileName);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        tvInfoName = view.findViewById(R.id.tvInfoName);
        tvInfoEmail = view.findViewById(R.id.tvInfoEmail);
        tvInfoPhone = view.findViewById(R.id.tvInfoPhone);
        etEditName = view.findViewById(R.id.etEditName);
        etEditPhone = view.findViewById(R.id.etEditPhone);
        TextInputLayout editNameLayout = view.findViewById(R.id.editNameLayout);
        TextInputLayout editPhoneLayout = view.findViewById(R.id.editPhoneLayout);

        refreshProfile();

        // Profile picture option
        TextView tvChangePhoto = view.findViewById(R.id.tvChangePhoto);
        tvChangePhoto.setOnClickListener(v -> pickPhoto.launch("image/*"));
        ivPhoto.setOnClickListener(v -> pickPhoto.launch("image/*"));

        // Update profile functionality
        Button btnSaveProfile = view.findViewById(R.id.btnSaveProfile);
        btnSaveProfile.setOnClickListener(v -> {
            String newName = etEditName.getText() != null ? etEditName.getText().toString().trim() : "";
            String newPhone = etEditPhone.getText() != null ? etEditPhone.getText().toString().trim() : "";

            editNameLayout.setError(null);
            editPhoneLayout.setError(null);

            if (newName.isEmpty()) {
                editNameLayout.setError("Name cannot be empty");
            } else if (newPhone.isEmpty()) {
                editPhoneLayout.setError("Phone number cannot be empty");
            } else if (newPhone.length() < 10) {
                editPhoneLayout.setError("Please enter a valid phone number");
            } else {
                session.updateProfile(newName, newPhone);
                refreshProfile();
                Toast.makeText(requireContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show();
            }
        });

        view.findViewById(R.id.btnProfileReviews).setOnClickListener(v -> {
            String uid = FirebaseAuth.getInstance().getUid();
            if (uid != null) {
                startActivity(new Intent(requireContext(), BookingActivity.class)
                        .putExtra("reviewUserId", uid));
            }
        });

        // Logout option on the profile screen
        Button btnLogout = view.findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            session.logout();
            FirebaseAuth.getInstance().signOut();
            Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void refreshProfile() {
        tvName.setText(session.getName());
        tvEmail.setText(session.getEmail());
        tvInfoName.setText(session.getName());
        tvInfoEmail.setText(session.getEmail());
        tvInfoPhone.setText(session.getPhone());
        etEditName.setText(session.getName());
        etEditPhone.setText(session.getPhone());
        String photoUri = session.getPhotoUri();
        if (photoUri != null) {
            ivPhoto.setImageURI(Uri.parse(photoUri));
        }
    }
}
