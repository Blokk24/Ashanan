package my.kuzovnikov.ashanan;

import android.content.res.Resources;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StrikethroughSpan;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import java.util.Arrays;


public class MainActivity extends AppCompatActivity {
    public SQLiteDatabase mainDB;

    ImageButton buttonMain;
    ImageButton buttonCatalog;
    ImageButton buttonCart;
    Resources resources;
    String[] identifiers;
    int currentFragmentTag = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setFragment(new HomeFragment());

        mainDB = openOrCreateDatabase("main.db", MODE_PRIVATE, null);

        String createTableProductsQuery = "CREATE TABLE IF NOT EXISTS products (" +
                                          "id TEXT PRIMARY KEY UNIQUE," +
                                          "amount INTEGER)";

        mainDB.execSQL(createTableProductsQuery);

        String createTableUsersQuery = "CREATE TABLE IF NOT EXISTS users (" +
                                       "email TEXT PRIMARY KEY UNIQUE," +
                                       "name TEXT,"+
                                       "password TEXT," +
                                       "isAuth INTEGER)";

        mainDB.execSQL(createTableUsersQuery);

        resources = getResources();
        identifiers = resources.getStringArray(R.array.product_identifiers);

        for (String identifier : identifiers){
            insertProductData(identifier, 0);
        }

        buttonMain = findViewById(R.id.button_main);
        buttonCatalog = findViewById(R.id.button_catalog);
        buttonCart = findViewById(R.id.button_cart);

        buttonMain.setBackgroundResource(R.color.bg3);
        buttonCatalog.setBackgroundResource(R.color.bg2);
        buttonCart.setBackgroundResource(R.color.bg2);

        //обработка нажатий навигации
        buttonMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetButtonColors();
                switchFragmentAnimated(new HomeFragment(), 1);
                buttonMain.setBackgroundResource(R.color.bg3);
            }
        });
        buttonCatalog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCatalog();
            }
        });
        buttonCart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetButtonColors();
                switchFragmentAnimated(new CartFragment(), 3);
                buttonCart.setBackgroundResource(R.color.bg3);
            }
        });

        ImageButton button_cabinet = findViewById(R.id.button_cabinet);

        //обработка нажатий кабинета
        button_cabinet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetButtonColors();
                switchFragmentAnimated(new ProfileFragment(), 0);
            }
        });
    }

    private void setFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, fragment).commit();
    }

    private void resetButtonColors() {
        buttonMain.setBackgroundResource(R.color.bg2);
        buttonCatalog.setBackgroundResource(R.color.bg2);
        buttonCart.setBackgroundResource(R.color.bg2);
    }

    public void insertProductData(String ukey, int amount){
        String insertQuery = "INSERT OR REPLACE INTO products (id, amount) VALUES (?, ?)";

        Object[] args = {ukey, amount};

        mainDB.execSQL(insertQuery, args);
    }

    public int readProductAmount(String key){
        String selectQuery = "SELECT * FROM products WHERE id = ?";

        Cursor cursor = mainDB.rawQuery(selectQuery, new String[] {key});

        int amount = 0;

        if (cursor.moveToFirst()) {
            int amountIndex = cursor.getColumnIndex("amount");

            amount = cursor.getInt(amountIndex);

            cursor.close();
        }

        return amount;
    }

    public void insertUserData(String email, String name, String password, int isAuth){
        String insertQuery = "INSERT OR REPLACE INTO users (email, name, password, isAuth) VALUES (?, ?, ?, ?)";

        Object[] args = {email, name, password, isAuth};

        mainDB.execSQL(insertQuery, args);
    }

    public void insertUserIsAuth(String email, int isAuth){
        String insertQuery = "UPDATE users SET isAuth = ? WHERE email = ?";

        Object[] args = {isAuth, email};

        mainDB.execSQL(insertQuery, args);
    }

    public void deleteUserData(String email){
        String insertQuery = "DELETE FROM users WHERE email = ?";

        Object[] args = {email};

        mainDB.execSQL(insertQuery, args);
    }

    public String readUserPassword(String email){
        String selectQuery = "SELECT * FROM users WHERE email = ?";

        Cursor cursor = mainDB.rawQuery(selectQuery, new String[] {email});

        String password = "";

        String[] columnNames = cursor.getColumnNames();
        Log.e("Database", "Все колонки в курсоре: " + Arrays.toString(columnNames));
        Log.e("nhu", String.valueOf(cursor.getCount()));

        if (cursor.moveToFirst()) {
            int passwordIndex = cursor.getColumnIndex("password");
            Log.e("nhu", String.valueOf(passwordIndex));
            password = cursor.getString(passwordIndex);
            Log.e("nhu", password);

            cursor.close();
        }

        return password;
    }

    public String readUserName(String email){
        String selectQuery = "SELECT * FROM users WHERE email = ?";

        Cursor cursor = mainDB.rawQuery(selectQuery, new String[] {email});

        String name = "";

        if (cursor.moveToFirst()) {
            int nameIndex = cursor.getColumnIndex("name");

            name = cursor.getString(nameIndex);

            cursor.close();
        }

        return name;
    }

    public String readEmailAuthUser(){

        String selectQuery = "SELECT * FROM users WHERE isAuth = 1";

        Cursor cursor = mainDB.rawQuery(selectQuery, null);

        String email = "";

        if (cursor.moveToFirst()) {
            int emailIndex = cursor.getColumnIndex("email");

            email = cursor.getString(emailIndex);

            cursor.close();
        }

        return email;
    }

    public void fill_catalog_item(View view, String identifier){
        TextView name_text = view.findViewById(R.id.name);
        ImageView product_image = view.findViewById(R.id.image);
        Button price_button = view.findViewById(R.id.price_button);

        int name_id = resources.getIdentifier(identifier, "string", getPackageName());
        int image_id = resources.getIdentifier(identifier, "drawable", getPackageName());
        int price_id = resources.getIdentifier(identifier, "integer", getPackageName());
        int no_discount_price_id = resources.getIdentifier("d_" + identifier, "integer", getPackageName());

        if (name_id != 0) name_text.setText(resources.getString(name_id));
        if (image_id != 0) product_image.setImageDrawable(resources.getDrawable(image_id));

        price_button.setPadding(0,0,0,0);
        if (price_id != 0) {
            int price = resources.getInteger(price_id);
            if (no_discount_price_id == 0) { //если скидки нет
                price_button.setText(Integer.toString(price) + "₽");
                price_button.setBackgroundColor(resources.getColor(R.color.prices));
            } else {
                int no_discount_price = resources.getInteger(no_discount_price_id);
                String price_text = Integer.toString(no_discount_price) + "₽\n" + price + "₽";
                SpannableString spannable = new SpannableString(price_text);

                //редактируем строку
                int oldPriceEnd = String.valueOf(no_discount_price).length() + 1;

                spannable.setSpan(new StrikethroughSpan(), 0, oldPriceEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                spannable.setSpan(new ForegroundColorSpan(Color.GRAY), 0, oldPriceEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                spannable.setSpan(new RelativeSizeSpan(0.7f), 0, oldPriceEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

                spannable.setSpan(new ForegroundColorSpan(Color.WHITE), oldPriceEnd+1, price_text.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

                price_button.setPadding(0,0,0,30);
                price_button.setText(spannable);
                price_button.setBackgroundColor(resources.getColor(R.color.accent3));
            }

            price_button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    insertProductData(identifier, readProductAmount(identifier)+1);
                    update_cart_counter();
                }
            });

        } else {
            price_button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    //pass
                }
            });
            price_button.setText("Нет в наличии");
            price_button.setBackgroundColor(resources.getColor(R.color.gray));
        }
    }

    public void update_cart_counter(){
        TextView cart_counter = findViewById(R.id.counter_badge);

        int total_amount = 0;

        for(String identifier : identifiers){
            total_amount += readProductAmount(identifier);
        }

        cart_counter.setVisibility(View.VISIBLE);
        cart_counter.setText(Integer.toString(total_amount));
    }

    public void switchFragmentAnimated(Fragment fragment, int fragmentTag){
        if (currentFragmentTag == fragmentTag && fragmentTag != 0) {
            setFragment(fragment);
            return;
        }

        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();

        if (fragmentTag == 0 || currentFragmentTag == 0){
            transaction.setCustomAnimations(
                    android.R.anim.fade_in,
                    android.R.anim.fade_out
            );
        } else if (currentFragmentTag < fragmentTag) {
            transaction.setCustomAnimations(
                    R.anim.slide_in_right,
                    R.anim.slide_out_left
            );
        } else {
            transaction.setCustomAnimations(
                    R.anim.slide_in_left,
                    R.anim.slide_out_right
            );
        }

        transaction.replace(R.id.fragment_container, fragment, String.valueOf(fragmentTag));

        transaction.commit();

        currentFragmentTag = fragmentTag;

        return;
    }

    public void openCatalog(){
        resetButtonColors();
        switchFragmentAnimated(new CatalogFragment(), 2);
        buttonCatalog.setBackgroundResource(R.color.bg3);
    }

    public void openLogIn(){
        switchFragmentAnimated(new LogInFragment(), 0);
    }

    public void openSignIn(){
        switchFragmentAnimated(new SignInFragment(), 0);
    }

    public void dumpDatabase() {
        Log.d("DATABASE_DEBUG", "=== ПОЛНЫЙ ДАМП БАЗЫ ДАННЫХ ===");

        // Получаем все таблицы
        Cursor cursor = mainDB.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null);

        try {
            if (cursor.moveToFirst()) {
                do {
                    String tableName = cursor.getString(0);
                    Log.d("DATABASE_DEBUG", "--- ТАБЛИЦА: " + tableName + " ---");

                    // Пропускаем системные таблицы
                    if (tableName.equals("android_metadata") || tableName.startsWith("sqlite_")) {
                        continue;
                    }

                    // Выводим все данные таблицы
                    dumpTableData(tableName);

                } while (cursor.moveToNext());
            }
        } finally {
            cursor.close();
        }
        Log.d("DATABASE_DEBUG", "=== КОНЕЦ ДАМПА ===");
    }

    private void dumpTableData(String tableName) {
        Cursor cursor = mainDB.rawQuery("SELECT * FROM " + tableName, null);

        try {
            // Получаем названия колонок
            String[] columnNames = cursor.getColumnNames();
            StringBuilder columns = new StringBuilder();
            for (String column : columnNames) {
                columns.append(column).append(" | ");
            }
            Log.d("DATABASE_DEBUG", "КОЛОНКИ: " + columns.toString());

            // Выводим все строки
            int rowCount = 0;
            while (cursor.moveToNext()) {
                StringBuilder row = new StringBuilder();
                for (int i = 0; i < columnNames.length; i++) {
                    String value = cursor.getString(i);
                    row.append(value != null ? value : "NULL").append(" | ");
                }
                Log.d("DATABASE_DEBUG", "СТРОКА " + (++rowCount) + ": " + row.toString());
            }

            Log.d("DATABASE_DEBUG", "Всего строк: " + rowCount);

        } finally {
            cursor.close();
        }
    }

}

