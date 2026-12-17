package edu.mobile.citydirectory;

import org.json.JSONObject;

import java.util.Locale;

final class Person {
    final String name;
    final String username;
    final String email;
    final String phone;
    final String website;
    final String city;
    final String street;
    final String suite;
    final String postcode;
    final String latitude;
    final String longitude;
    final String company;
    final String catchPhrase;
    final String business;

    Person(JSONObject data) {
        JSONObject address = data.optJSONObject("address");
        JSONObject geo = address == null ? null : address.optJSONObject("geo");
        JSONObject workplace = data.optJSONObject("company");

        name = text(data, "name");
        username = text(data, "username");
        email = text(data, "email");
        phone = text(data, "phone");
        website = text(data, "website");
        city = text(address, "city");
        street = text(address, "street");
        suite = text(address, "suite");
        postcode = text(address, "zipcode");
        latitude = text(geo, "lat");
        longitude = text(geo, "lng");
        company = text(workplace, "name");
        catchPhrase = text(workplace, "catchPhrase");
        business = text(workplace, "bs");
    }

    boolean matches(String term) {
        return name.toLowerCase(Locale.ROOT).contains(term)
                || city.toLowerCase(Locale.ROOT).contains(term);
    }

    private static String text(JSONObject object, String key) {
        return object == null || object.isNull(key) ? "" : object.optString(key).trim();
    }
}
