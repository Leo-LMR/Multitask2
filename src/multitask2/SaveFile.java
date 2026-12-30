package multitask2;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.nio.file.StandardOpenOption;
import java.io.UncheckedIOException;
import java.util.Collections;

public class SaveFile{
    
    public void saveScore(Path path, int score, String name){
        try{
            Files.writeString(path, name + " : " + score + "\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        }
        catch (IOException e){
            e.printStackTrace();
            throw new UncheckedIOException(e);
        }
    }
    
    public List<String> recupScore(Path path){
        try{
            if(Files.notExists(path))
                return Collections.emptyList();
            
            return Files.readAllLines(path, StandardCharsets.UTF_8);
        }
        catch (IOException e){
            e.printStackTrace();
            throw new UncheckedIOException(e);
        }
    }
}