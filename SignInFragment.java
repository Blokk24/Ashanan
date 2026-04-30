package my.kuzovnikov.ashanan;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class SignInFragment extends Fragment {

    MainActivity mainActivity;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        return inflater.inflate(R.layout.fragment_sign_in, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mainActivity = (MainActivity) getActivity();

        Button log_in_button = view.findViewById(R.id.log_in_button);
        Button sign_in_button = view.findViewById(R.id.sign_in_button);

        EditText name_edit = view.findViewById(R.id.sign_in_name);
        EditText email_edit = view.findViewById(R.id.sign_in_email);
        EditText password_edit = view.findViewById(R.id.sign_in_password);

        TextView name_title = view.findViewById(R.id.title_name);
        TextView email_title = view.findViewById(R.id.title_email);
        TextView password_title = view.findViewById(R.id.title_password);

        sign_in_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String input_name = name_edit.getText().toString();
                String input_email = email_edit.getText().toString();
                String input_password = password_edit.getText().toString();



                if (input_name.isEmpty()) {
                    name_title.setText("Введите имя!");
                    name_title.setTextColor(Color.RED);
                } else if ( !(input_email.contains("@")) || !(input_email.contains("mail")) || !(input_email.contains(".")) || input_email.length() < 8 ) {
                    email_title.setText("Почта неверного формата!");
                    email_title.setTextColor(Color.RED);
                } else if (input_password.length() < 8){
                    password_title.setText("Пароль слишком короткий");
                    password_title.setTextColor(Color.RED);
                } else {
                    mainActivity.insertUserData(input_email, input_name, input_password, 1);
                    mainActivity.switchFragmentAnimated(new ProfileFragment(), 0);
                }
            }
        });

        log_in_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainActivity.openSignIn();
            }
        });

    }

}
