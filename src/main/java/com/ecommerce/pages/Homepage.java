package com.ecommerce.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class Homepage {

    private final Page p ;
    private final Locator signUpLogin;
    private final Locator productsLink;
    private final Locator loggedInText;

    public Homepage(Page p){
        this.p = p;
        //user-facing locators verified via PWInspector
        this.signUpLogin = p.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Signup/Login"));
        this.productsLink = p.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("products"));
        this.loggedInText = p.locator("a:has-text('Logged in as')");
    }

    public LoginPage goToLoginPage(){
        p.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Signup / Login")).click();
        return new LoginPage(p); // page chaining : returns next page object
    }

    public ProductsPage goToProductsPage(){
        productsLink.click();
        return new ProductsPage(p);
    }

    public Locator getLoggedInBanner(){
        return loggedInText;
    }
}
