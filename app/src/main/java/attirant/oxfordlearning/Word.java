package attirant.oxfordlearning;

import android.support.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

public class Word implements Comparable<Word>{
    public int wid;
    public String word;
    public List<String> means;
    public List<String> contents;
    public List<String> types;
    public Word(){
        word = "";
        means = new ArrayList<>();
        contents = new ArrayList<>();
        types = new ArrayList<>();
    }

    @Override
    public int compareTo(@NonNull Word o) {
        return word.toLowerCase().compareTo(o.word.toLowerCase());
    }
}
