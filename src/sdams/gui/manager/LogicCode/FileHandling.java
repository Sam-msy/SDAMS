package sdams.gui.manager.LogicCode;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class FileHandling {

    //create file
    public static void createfile(String fname){
        try {
            File newFile = new File(fname);
            if (newFile.createNewFile()){
                System.out.println("File created: " + newFile.getName());
            }
            else{
                System.out.println("File alreadt exists.");
            }
        } 
        catch (IOException e) {
            System.out.println("ERROR !!!" + e.getMessage());//shows error with short message
        } 
    }

    //read file (display data)
    public static void readFile(String fname){
        File read_file = new File(fname);
        try{
            BufferedReader rfile = new BufferedReader(new FileReader(read_file));
            String line;
            while((line = rfile.readLine()) != null){
                System.out.println(line);
            }
        } catch (FileNotFoundException e) {
            System.out.println("ERROR !!!" + e.getMessage());//shows error with short message
        }catch (IOException e){
            System.out.println("ERROR !!!" + e.getMessage());
        }
    }

    //write file (append)
    public static void wrtieFile(String fname, String dataInput){
        try (FileWriter write_file = new FileWriter(fname, true)){
            if("false".equals(dataInput)){
                System.out.println("Unsuccessful write file !!!");
            }else{
                write_file.write(System.lineSeparator()+dataInput);
                System.out.println("Successful write file !!!");
            }
        } catch (IOException e) {
            System.out.println("ERROR !!!" + e.getMessage());//shows error with short message
        }
    }
}
