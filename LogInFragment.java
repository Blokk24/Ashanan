package my.kuzovnikov.ashanan;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class LogInFragment extends Fragment {

    MainActivity mainActivity;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        return inflater.inflate(R.layout.fragment_log_in, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mainActivity = (MainActivity) getActivity();

        Button log_in_button = view.findViewById(R.id.log_in_button);
        Button sign_in_button = view.findViewById(R.id.sign_in_button);

        EditText email_edit = view.findViewById(R.id.log_in_email);
        EditText password_edit = view.findViewById(R.id.log_in_password);

        TextView email_title = view.findViewById(R.id.title_email);
        TextView password_title = view.findViewById(R.id.title_password);

        log_in_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String input_email = email_edit.getText().toString();
                String input_password = password_edit.getText().toString();

                String password = mainActivity.readUserPassword(input_email);

                if (password.isEmpty()) {
                    email_title.setText("Такой записи не существует!");
                    email_title.setTextColor(Color.RED);
                } else if (!password.equals(input_password)){
                    password_title.setText("Пароль неверный!");
                    password_title.setTextColor(Color.RED);
                } else {
                    mainActivity.insertUserIsAuth(input_email, 1);
                    mainActivity.switchFragmentAnimated(new ProfileFragment(), 0);

                }
            }
        });

        sign_in_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainActivity.openSignIn();
            }
        });
    }

}
