package com.ecommerce.tests;

import com.ecommerce.api.AccountApiHelper;
import com.ecommerce.base.BaseTest;
import com.ecommerce.factory.PlaywrightFactory;
import com.ecommerce.pages.Homepage;
import com.ecommerce.pages.LoginPage;
import com.ecommerce.pages.ProductsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class EcommerceE2E extends BaseTest {

    @Test(groups = {"smoke","regression"} , description = "TC_02: Seed user via API, login via UI, then delete user via API")
    public void verifyHybridApiAndUiLogin(){
        String uniqueEmail = "owl_" + System.currentTimeMillis() + "@testqa.com";
        String password = "Password@123";
        String userName = "Srinivas";

        //1. ARRANGE(API): Create user in 0.3s w/o touching ui
        int createStatus = AccountApiHelper.createUser(PlaywrightFactory.getPlaywright(),userName,uniqueEmail,password);
        Assert.assertEquals(createStatus,201,"API user creation failed");

        try{
            //2. navigate to login page and sign in
            Homepage hp = new Homepage(p);
            LoginPage lp = hp.goToLoginPage();
            hp = lp.loginValidUser(uniqueEmail,password);

            //3. assert : pw auto-retry
            assertThat(hp.getLoggedInBanner()).containsText("Logged in as " + userName);
        } finally {
            //4. cleanup
            int deleteStatus = AccountApiHelper.deleteUser(PlaywrightFactory.getPlaywright(), uniqueEmail,password);
            Assert.assertEquals(deleteStatus, 200 , "API user cleanup failed");
        }
    }

    @Test(groups = {"regression"}, description = "TC_03: Verify error message on invalid login")
    public void verifyInvalidLoginError(){
        Homepage hp = new Homepage(p);
        LoginPage lp = hp.goToLoginPage();
        lp.attemptInvalidLogin("no_user_999@testqa.com","WrongPass123");

        assertThat(lp.getErrorMessage()).hasText("Your email or password is incorrect!");
    }

    @Test(groups = {"smoke","regression"}, description = "TC_04: Verify product search returns matching items")
    public void verifyProductSearch(){
        Homepage hp = new Homepage(p);
        ProductsPage pp = hp.goToProductsPage();
        pp.searchProduct("Tshirt");

        assertThat(pp.getSearchHeading()).isVisible();
        Assert.assertTrue(pp.getProductResultCount() > 0, "Expected at least 1 product in search results");
    }



}
