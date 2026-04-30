package my.kuzovnikov.ashanan;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import java.io.BufferedReader;

public class ProfileFragment extends Fragment {
    View state_profile;
    View state_not_authorized;
    MainActivity mainActivity;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mainActivity = (MainActivity) getActivity();

        //рабочий код
        state_profile = view.findViewById(R.id.state_profile);
        state_not_authorized = view.findViewById(R.id.state_not_authorized);

        Button button_to_authorize = view.findViewById(R.id.button_to_authorize);
        Button button_log_out = view.findViewById(R.id.profile_log_out);
        Button button_delete = view.findViewById(R.id.profile_delete_account);

        String email = mainActivity.readEmailAuthUser();
        String name = mainActivity.readUserName(email);

        TextView name_text = view.findViewById(R.id.profile_name);
        TextView email_text = view.findViewById(R.id.profile_email);

        if (email.isEmpty()) {
            setState(state_not_authorized);
        } else {
            setState(state_profile);
            name_text.setText(name);
            email_text.setText(email);
        }

        button_to_authorize.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainActivity.openLogIn();
            }
        });

        button_log_out.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setState(state_not_authorized);
                mainActivity.insertUserIsAuth(email, 0);
            }
        });

        button_delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setState(state_not_authorized);
                mainActivity.deleteUserData(email);
            }
        });

    }

    public void setState(View state){
        state_not_authorized.setVisibility(View.GONE);
        state_profile.setVisibility(View.GONE);

        state.setVisibility(View.VISIBLE);
    }
}
