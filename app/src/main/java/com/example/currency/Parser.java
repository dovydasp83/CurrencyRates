package com.example.currency;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.Locale;

public class Parser {
    public ArrayList<String> parseData(String data) throws JSONException {
        ArrayList<String> currencies = new ArrayList<>();
        JSONObject json = new JSONObject(data);

        Iterator<String> keys = json.keys();

        while (keys.hasNext()) {

            String key = keys.next();

            JSONObject currency = json.getJSONObject(key);

            String code = currency.getString("code");
            String name = currency.getString("name");
            double rate = currency.getDouble("rate");

            String formattedRate = String.format(
                    Locale.US, "%.3f", rate
            );

            currencies.add(code + " - " + formattedRate + " (" + name + ")");        }

        Collections.sort(currencies);
        return currencies;
    }
}
