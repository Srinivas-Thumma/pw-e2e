package com.ecommerce.base;

import com.ecommerce.factory.PlaywrightFactory;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.nio.file.Paths;

// Runs before and after every test
public class BaseTest {

    protected Page p;

    @BeforeMethod(alwaysRun = true)
    public void setUP(){
        p = PlaywrightFactory.initBrowser();

        //  start recording trace(sc + DOM snapshot + n/w) before every test
        PlaywrightFactory.getContext().tracing().start(
                new Tracing.StartOptions()
                        .setScreenshots(true)
                        .setSnapshots(true)
                        .setSources(true)
        );
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult itr){
        //save trace.zip only if test failed , otherwise discard
        if (itr.getStatus() == ITestResult.FAILURE){
            String tp = "target/traces/" + itr.getName() + "_trace.zip";
            PlaywrightFactory.getContext().tracing().stop(
                    new Tracing.StopOptions().setPath(Paths.get(tp))
            );
        } else PlaywrightFactory.getContext().tracing().stop();

        PlaywrightFactory.closeBrowser();
    }

}
