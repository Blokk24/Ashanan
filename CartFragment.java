package my.kuzovnikov.ashanan;

import android.content.res.Resources;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CartFragment extends Fragment {

    View state_not_authorized;
    View state_clear_cart;
    View state_products_list;
    RecyclerView recycler_list;
    MainActivity mainActivity;
    Resources resources;
    String[] all_identifiers;
    List<String> notNull_identifiers;
    Button button_to_pay;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        return inflater.inflate(R.layout.fragment_cart, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mainActivity = (MainActivity) getActivity();

        state_not_authorized = view.findViewById(R.id.state_not_authorized);
        state_clear_cart = view.findViewById(R.id.state_clear_cart);
        state_products_list = view.findViewById(R.id.state_products_list);
        recycler_list = view.findViewById(R.id.recycler_list);
        recycler_list.setLayoutManager(new LinearLayoutManager(mainActivity));

        resources = getResources();
        all_identifiers = resources.getStringArray(R.array.product_identifiers);

        notNull_identifiers = new ArrayList<>();

        for (String identifier : all_identifiers){
            int amount = mainActivity.readProductAmount(identifier);
            if (amount > 0){
                notNull_identifiers.add(identifier);
            }
        }

        setupRecyclerView();
        String email = mainActivity.readEmailAuthUser();

        if (email.isEmpty()) {
            setState(state_not_authorized);
        } else
            if (notNull_identifiers.isEmpty()) {
            setState(state_clear_cart);
        } else {
            setState(state_products_list);
        }

        Button button_to_authorize = view.findViewById(R.id.button_to_authorize);
        Button button_to_catalog = view.findViewById(R.id.button_to_catalog);

        button_to_authorize.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainActivity.openLogIn();
            }
        });

        button_to_catalog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainActivity.openCatalog();
            }
        });

        button_to_pay = view.findViewById(R.id.button_to_pay);
        update_button_to_pay();
        button_to_pay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LayoutInflater inflater = getLayoutInflater();
                View layout = inflater.inflate(R.layout.bought_toast, (ViewGroup) view.findViewById(R.id.custom_toast_container));

                Toast toast = new Toast(mainActivity.getApplicationContext());
                toast.setGravity(Gravity.CENTER_VERTICAL, 0, 500);
                toast.setDuration(Toast.LENGTH_LONG);
                toast.setView(layout);
                toast.getView().setBackgroundColor(Color.TRANSPARENT);
                toast.show();
                clearCart();
            }
        });
    }

    private void setupRecyclerView() {
        RecyclerView.Adapter adapter = new RecyclerView.Adapter() {
            @NonNull @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart_product, parent, false);
                return new RecyclerView.ViewHolder(view) {};
            }

            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
                View view = holder.itemView;
                String identifier = notNull_identifiers.get(position);

                int amount = mainActivity.readProductAmount(identifier);

                TextView name_text = view.findViewById(R.id.name);
                ImageView product_image = view.findViewById(R.id.image);
                TextView amount_text = view.findViewById(R.id.text_amount);
                Button plus_button = view.findViewById(R.id.button_plus);
                Button minus_button = view.findViewById(R.id.button_minus);
                TextView single_price_text = view.findViewById(R.id.text_product_single_price);
                TextView total_price_text = view.findViewById(R.id.text_product_total_price);

                int name_id = resources.getIdentifier(identifier, "string", getActivity().getPackageName());
                int image_id = resources.getIdentifier(identifier, "drawable", getActivity().getPackageName());
                int price_id = resources.getIdentifier(identifier, "integer", getActivity().getPackageName());

                if (name_id != 0) name_text.setText(resources.getString(name_id));
                if (image_id != 0) product_image.setImageDrawable(resources.getDrawable(image_id));

                if (price_id != 0) {
                    int price = resources.getInteger(price_id);

                    single_price_text.setText(Integer.toString(price) + "₽");

                    total_price_text.setText(Integer.toString(price * amount) + "₽");
                }

                amount_text.setText(Integer.toString(amount));

                plus_button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        mainActivity.insertProductData(identifier, mainActivity.readProductAmount(identifier)+1);
                        notifyItemChanged(holder.getAdapterPosition());

                        mainActivity.update_cart_counter();
                        update_button_to_pay();
                    }
                });

                minus_button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        int new_amount = mainActivity.readProductAmount(identifier) - 1;
                        mainActivity.insertProductData(identifier, new_amount);
                        if (new_amount <= 0){
                            notNull_identifiers.remove(identifier);
                            notifyItemRemoved(holder.getAdapterPosition());
                        } else {
                            notifyItemChanged(holder.getAdapterPosition());
                        }

                        if (notNull_identifiers.isEmpty()) {
                            setState(state_clear_cart);
                        }

                        mainActivity.update_cart_counter();
                        update_button_to_pay();
                    }
                });
            }

            @Override
            public int getItemCount() {
                return notNull_identifiers.toArray().length;
            }
        };

        recycler_list.setAdapter(adapter);

    }

    public void setState(View state){
        state_not_authorized.setVisibility(View.GONE);
        state_clear_cart.setVisibility(View.GONE);
        state_products_list.setVisibility(View.GONE);

        state.setVisibility(View.VISIBLE);
    }

    public void clearCart(){
        for (String identifier : all_identifiers){
            mainActivity.insertProductData(identifier, 0);
        }
        setState(state_clear_cart);
        mainActivity.update_cart_counter();
    }

    public void update_button_to_pay(){
        int total_price = 0;
        for (String identifier : notNull_identifiers){
            int price_id = resources.getIdentifier(identifier, "integer", getActivity().getPackageName());
            if (price_id != 0) {
                int price = resources.getInteger(price_id);
                total_price += mainActivity.readProductAmount(identifier) * price;
            }
        }

        button_to_pay.setText("Оплатить " + Integer.toString(total_price) + "₽");
    }
}
