package com.ecommerce.factory;

import com.ecommerce.utils.ConfigReader;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitUntilState;

// starts and stops browser
public class PlaywrightFactory {

    // ThreadLocal gives each parallel test its own isolated browser instance
    private static final ThreadLocal<Playwright> tpw = new ThreadLocal<>();
    private static final ThreadLocal<Browser> tb = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext> tbc = new ThreadLocal<>();
    private static final ThreadLocal<Page> tp = new ThreadLocal<>();

    public static Page getPage(){
        return tp.get();
    }

    public static BrowserContext getContext(){
        return tbc.get();
    }

    public static Playwright getPlaywright(){
        return tpw.get();
    }

    public static Page initBrowser(){
        String bName = ConfigReader.get("browser").toLowerCase();
        boolean isHeadless = Boolean.parseBoolean(ConfigReader.get("headless"));

        //1. start pw engine
        Playwright pw = Playwright.create();
        tpw.set(pw);

        //2.Lauch selected browser
        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions()
                .setHeadless(isHeadless);

        Browser browser = switch (bName){
            case "firefox" -> pw.firefox().launch(launchOptions);
            case "webkit" -> pw.webkit().launch(launchOptions);
            default -> pw.chromium().launch(launchOptions);
        };
        tb.set(browser);

        //3.Create an isolated context(clean cookies/cache per test)
        BrowserContext context = browser.newContext(
                new Browser.NewContextOptions().setViewportSize(1920,1080)
        );

        //4.Block google pop ups
        context.route("**/*" , route -> {
            String url = route.request().url();
            if (url.contains("googleads") || url.contains("doubleclick") || url.contains("googlesyndication")){
                route.abort();
            }else route.resume();
        });
        tbc.set(context);

        //5. open a tab and navigate to baseURl
        Page p = context.newPage();
        tp.set(p); // stores page for currently executing thread

        //adding timeout for loading of site
        p.navigate(ConfigReader.get("baseUrl"), new Page.NavigateOptions()
                .setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
                .setTimeout(60000));

        return p;
    }

    public static void closeBrowser(){
        //close in reverse order and remove Threadlocal to prevent memory leaks
        if (tp.get() != null){
            tp.get().close();
            tp.remove();
        }

        if (tbc.get() != null){
            tbc.get().close();
            tbc.remove();
        }

        if (tb.get() != null){
            tb.get().close();
            tb.remove();
        }

        if (tpw.get() != null){
            tpw.get().close();
            tpw.remove();
        }
    }
}

//.remove() - cleans up thread memory after each test finishes.