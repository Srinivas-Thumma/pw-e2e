package com.ecommerce.api;

import com.ecommerce.utils.ConfigReader;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.FormData;
import com.microsoft.playwright.options.RequestOptions;

public class AccountApiHelper {

    private static final ObjectMapper map = new ObjectMapper();

    public static int createUser(Playwright pw, String name , String email , String password){
        APIRequestContext req = pw.request().newContext(
                new APIRequest.NewContextOptions().setBaseURL(ConfigReader.get("baseUrl"))
        );

        FormData fd = FormData.create()
                .set("name",name)
                .set("email",email)
                .set("password",password)
                .set("title","Mr")
                .set("birth_date", "10")
                .set("birth_month", "May")
                .set("birth_year", "1999")
                .set("firstname", name)
                .set("lastname", "Tester")
                .set("company", "QA Labs")
                .set("address1", "123 MG Road")
                .set("country", "India")
                .set("zipcode", "560001")
                .set("state", "Karnataka")
                .set("city", "Bengaluru")
                .set("mobile_number", "9876543210");

        APIResponse res = req.post("/api/createAccount", RequestOptions.create().setForm(fd));
        int apiCode = extractResponseCode(res.text());
        req.dispose();
        return apiCode; // Expect 201
    }

    public static int deleteUser(Playwright pw , String email , String password){
        APIRequestContext req = pw.request().newContext(
                new APIRequest.NewContextOptions().setBaseURL(ConfigReader.get("baseUrl"))
        );

        FormData fd = FormData.create()
                .set("email",email)
                .set("password",password);

        APIResponse res = req.delete("/api/deleteAccount" , RequestOptions.create().setForm(fd));
        int apiCode = extractResponseCode(res.text());
        req.dispose();
        return apiCode;
    }

    // this method parses JSON body , site returns 200 even when api fails
    private static int extractResponseCode(String resBody){
        try {
            JsonNode json = map.readTree(resBody);
            return json.get("responseCode").asInt(-1);
        }catch (Exception e){
            throw new RuntimeException("Failed to parse API response"+ resBody,e);
        }
    }

}
