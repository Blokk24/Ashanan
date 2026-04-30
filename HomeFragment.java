package my.kuzovnikov.ashanan;

import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        MainActivity mainActivity = (MainActivity) getActivity();

        LinearLayout discounts_container = view.findViewById(R.id.discounts_container);

        Resources resources = getResources();

        View.OnClickListener toCatalog_clickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        };

        String[] identifiers = resources.getStringArray(R.array.product_identifiers);

        for (String identifier : identifiers) {
            if (resources.getIdentifier("d_" + identifier, "integer", getActivity().getPackageName()) != 0){
                View discount_view = LayoutInflater.from(getContext()).inflate(R.layout.item_catalog_product, discounts_container, false);
                mainActivity.fill_catalog_item(discount_view, identifier);
                discounts_container.addView(discount_view);
            }
        }

        ImageButton button_promo_pizza = view.findViewById(R.id.button_promo_pizza);
        ImageButton button_promo_potato = view.findViewById(R.id.button_promo_potato);
        ImageButton button_promo_anti = view.findViewById(R.id.button_promo_anti);

        View.OnClickListener toCatalog = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainActivity.openCatalog();
            }
        };

        //button_promo_potato.setOnClickListener(toCatalog);
        button_promo_potato.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainActivity.dumpDatabase();
            }
        });
        //button_promo_pizza.setOnClickListener(toCatalog);
        button_promo_pizza.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainActivity.insertUserData("emai", "nam", "paswor", 0);
            }
        });
        button_promo_anti.setOnClickListener(toCatalog);

    }

}
