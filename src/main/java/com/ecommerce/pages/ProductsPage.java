package com.ecommerce.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.PrimitiveIterator;

public class ProductsPage {

    private final Page p;
    private final Locator serachIp;
    private final Locator searchBtn ;
    private final Locator searchProductsHeading;
    private final Locator productCards;

    public ProductsPage(Page p){
        this.p = p;
        this.serachIp = p.locator("#search_product");
        this.searchBtn = p.locator("#submit_search");
        this.searchProductsHeading = p.locator("h2.title:has-text('Searched Products')");
        this.productCards = p.locator(".features_items .product-image-wrapper");
    }

    public void searchProduct(String pName){
        serachIp.fill(pName);
        searchBtn.click();
    }

    public Locator getSearchHeading(){
        return searchProductsHeading;
    }

    public int getProductResultCount(){
        return productCards.count();
    }
}
