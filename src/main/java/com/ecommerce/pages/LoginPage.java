package com.ecommerce.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class LoginPage {

    private final Page p;
    private final Locator loginEmail;
    private final Locator loginPass;
    private final Locator loginBtn;
    private final Locator loginError;

    public LoginPage(Page p){
        this.p = p;
        //scoped inside login form , so it never collides with signup email
        Locator lf = p.locator("form[action='/login']");
        this.loginEmail = lf.getByPlaceholder("Email Address");
        this.loginPass = lf.getByPlaceholder("Password");
        this.loginBtn = lf.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Login"));
        this.loginError = lf.locator("p");
    }

    public Homepage loginValidUser(String email , String password){
        loginEmail.fill(email);
        loginPass.fill(password);
        loginBtn.click();
        return new Homepage(p);
    }

    public void attemptInvalidLogin(String email , String password){
        loginEmail.fill(email);
        loginPass.fill(password);
        loginBtn.click();
    }

    public Locator getErrorMessage(){
        return loginError;
    }

    //
}
