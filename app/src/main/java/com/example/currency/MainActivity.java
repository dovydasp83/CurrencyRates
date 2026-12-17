package com.example.currency;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Locale;

import org.json.JSONException;

public class MainActivity extends AppCompatActivity {

    private ListView currencyList;
    private ArrayList<String> currencyRates; // stores currency rates
    private ArrayAdapter<String> currencyAdapter; // connects data to listview
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final ArrayList<String> allCurrencies = new ArrayList<>();
    private EditText currencySearch;

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        currencyList = findViewById(R.id.currencyList);
        currencyRates = new ArrayList<>();

        currencyAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                currencyRates
        );

        currencyList.setAdapter(currencyAdapter);
        currencySearch = findViewById(R.id.currencySearch);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        setupSearch();
        loadCurrencies();

    }

    private void loadCurrencies() {
        executor.execute(() -> {
            DataLoader dataLoader = new DataLoader();

            try {
                String data = dataLoader.downloadData(
                        "https://www.floatrates.com/daily/eur.json"
                );

                Parser parser = new Parser();

                ArrayList<String> parsedCurrencies = parser.parseData(data);

                runOnUiThread(() -> {
                    allCurrencies.clear();
                    allCurrencies.addAll(parsedCurrencies);
                    filterCurrencies(currencySearch.getText().toString());
                });

            } catch (IOException | JSONException e) {
                Log.e("CurrencyData", "Loading failed", e);

                runOnUiThread(() -> {
                    Toast.makeText(this,
                            "Failed to load currency rates",
                            Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void setupSearch() {
        currencySearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterCurrencies(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void filterCurrencies(String query) {
        currencyRates.clear();

        String search = query.trim().toLowerCase(Locale.ROOT);

        for (String currency : allCurrencies) {
            if (currency.toLowerCase(Locale.ROOT).contains(search)) {
                currencyRates.add(currency);
            }
        }

        currencyAdapter.notifyDataSetChanged();
    }
}