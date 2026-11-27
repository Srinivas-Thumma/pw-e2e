package com.ecommerce.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

// reads URL and browser from a file
public class ConfigReader {

    private static final Properties properties = new Properties();

    static {
        try (FileInputStream fis = new FileInputStream("src/test/resources/config.properties")){
            properties.load(fis);
        }catch (IOException e){
            throw new RuntimeException("Failed to load config Files" ,e);
        }
    }

    public static String get(String key){
        //1.check if value was passed via maven cli (eg , -Dbrowser=firefox)
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isEmpty()){
            return systemValue;
        }
        //2. otherwise fall back to config.properties
        return properties.getProperty(key);
    }
}
