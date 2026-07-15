package utils;


import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Map;


public class FileWriterUtil {


    public static void write(
            List<Map<String,String>> data
    ){

        try(FileWriter writer =
                    new FileWriter("products.txt")) {


            for(Map<String,String> product:data){

                writer.write(
                        product.get("name")
                                + ", "
                                + product.get("price")
                                + "\n"
                );
            }


        }catch(IOException e){

            throw new RuntimeException(e);

        }

    }
}