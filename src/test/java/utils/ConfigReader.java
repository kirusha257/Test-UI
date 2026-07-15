package utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class ConfigReader {

    private static final Properties properties = new Properties();

    static {

        try(InputStream input =
                    ConfigReader.class.getClassLoader()
                            .getResourceAsStream("test.properties")) {

            properties.load(
                    new InputStreamReader(
                            input,
                            StandardCharsets.UTF_8
                    )
            );

        } catch(IOException e){
            throw new RuntimeException(e);
        }
    }


    public static String get(String key){

        return properties.getProperty(key);

    }
}