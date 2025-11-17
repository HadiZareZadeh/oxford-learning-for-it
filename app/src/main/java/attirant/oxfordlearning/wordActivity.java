package attirant.oxfordlearning;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.support.annotation.RequiresApi;
import android.support.v7.app.AppCompatActivity;
import android.text.Html;
import android.text.Spanned;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import javax.net.ssl.HttpsURLConnection;

public class wordActivity extends AppCompatActivity {
    DatabaseHandler db;
    String resultOfOxford;

    ListView contents;
    TextView means;
    TextView word;
    TextView type;
    ImageView VoiceIcon;
    ImageView fav;
    TextToSpeech t1;
    String Word;
    List<Word> favorites;
    Word CurWord;

    @RequiresApi(api = Build.VERSION_CODES.N)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_word);
        word = findViewById(R.id.WordActivityWord);
        contents = findViewById(R.id.WordActivityContents);
        means = findViewById(R.id.WordActivityMeans);
        VoiceIcon = findViewById(R.id.WordActivityVoiceIcon);
        type = findViewById(R.id.WordActivityType);
        fav = findViewById(R.id.WordActivityFav);

        Word = getIntent().getStringExtra("WORD");
        word.setText(Word.toLowerCase());

        db = new DatabaseHandler(getBaseContext());
        db.open();
        CurWord = db.getWord(Word);
        favorites = db.getFavoriteWords();
        db.setHistoryWord(CurWord.wid);

        if (isFavorite()) {
            fav.setImageResource(R.drawable.ic_favorite);
        } else {
            fav.setImageResource(R.drawable.ic_not_favorite);
        }
        db.close();

        List<String> TYPES = CurWord.types;
        if (TYPES != null && TYPES.size() > 0) {
            StringBuilder typesText = new StringBuilder();
            for (int i = 0; i < TYPES.size(); i++) {
                if (!TYPES.get(i).trim().isEmpty()) {
                    typesText.append(TYPES.get(i).trim());
                    if (i + 1 < TYPES.size())
                        typesText.append(", ");
                }
            }
            type.setText(typesText);
        }else{
            if(isNetworkAvailable() && !Word.contains(" ")){
                new CallbackTask().execute(UrlForOxford(CurWord.word), String.valueOf(CurWord.wid));
            }
        }

        List<String> MEANS = CurWord.means;
        if (MEANS != null && MEANS.size() != 0) {
            StringBuilder meansText = new StringBuilder();
            for (int i = 0; i < MEANS.size(); i++) {
                if (!MEANS.get(i).trim().isEmpty()) {
                    meansText.append(MEANS.get(i));
                    if (i + 1 < MEANS.size())
                        meansText.append(" - ");
                }
            }
            means.setText(meansText);
        }

        String[] wordsPart = CurWord.word.split(" ");

        List<HashMap<String, String>> contentsList = new ArrayList<>();
        for (String s : CurWord.contents) {
            HashMap<String, String> t = new HashMap<>();
            if (s.charAt(s.length() - 1) != '.')
                s += ".";

            String[] ss = s.split(" ");
            s = "";

            boolean checked = false;
            int i = 0;

            for (String s1 : ss) {
                if (checked) {
                    i++;
                    if (i + 1 == wordsPart.length)
                        checked = false;
                } else {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.KITKAT) {

                        if (s1.contains(CurWord.word)) {
                            s = String.format("%s%s", s, String.format("<b>%s</b> ", s1));
                        } else if (s1.equals(wordsPart[0])) {
                            s = String.format("%s<b>", s);
                            for (String wp : wordsPart) {
                                s = String.format("%s%s ", s, wp);
                            }
                            s = String.format("%s</b>", s);
                            checked = true;
                            i++;
                        } else {
                            s = String.format("%s%s", s, s1 + " ");
                        }
                    } else {
                        s = String.format("%s%s ", s, s1);
                    }
                }
            }
            char firstLetter = s.charAt(0);
            if (firstLetter >= 'a' && firstLetter <= 'z') {
                String temp = s.substring(1);
                int code = (int)firstLetter - 32;
                temp = (char)code + temp;
                s = temp;
            }
            t.put("content", s);
            contentsList.add(t);
        }

        String[] from = {"content"};

        int[] to = {R.id.contentRowText};

        SimpleAdapter adb = new SimpleAdapter(
                getBaseContext(), contentsList, R.layout.content_row, from, to
        );

        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.KITKAT) {
            adb.setViewBinder(new SimpleAdapter.ViewBinder() {
                                  public boolean setViewValue(View view, Object data, String textRepresentation) {
                                      if (data instanceof Spanned && view instanceof TextView) {
                                          ((TextView) view).setText((Spanned) data);
                                      } else {
                                          ((TextView) view).setText(Html.fromHtml(String.valueOf(data)));
                                      }
                                      db.open();
                                      ((TextView) view).setTextSize(db.getFontSize());
                                      db.close();
                                      return true;
                                  }
                              }
            );
        }
        contents.setAdapter(adb);

        t1 = new TextToSpeech(getApplicationContext(), new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if(status != TextToSpeech.ERROR) {
                    t1.setLanguage(Locale.UK);
                }
            }
        });

        VoiceIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String toSpeak = word.getText().toString();
                if(!t1.isSpeaking())
                    t1.speak(toSpeak, TextToSpeech.QUEUE_FLUSH, null);
            }
        });

    }

    public boolean isFavorite(){
        for (Word s: favorites) {
            if(s.word.equals(CurWord.word)){
                return true;
            }
        }
        return false;
    }

    public void onImgFavoriteClick( View v ){
        db.open();
        if( db.isFavorite(CurWord.wid) )
        {
            db.removeFavoriteWord(CurWord.wid);
            fav.setImageResource( R.drawable.ic_not_favorite );
        }
        else
        {
            db.setFavoriteWord(CurWord.wid);
            fav.setImageResource( R.drawable.ic_favorite );
        }

        db.close();
    }

    public void onPause(){
        if(t1 != null){
            t1.stop();
            t1.shutdown();
        }
        super.onPause();
    }


    private String UrlForOxford(String word){
        final String language = "en";
        final String word_id = word.toLowerCase();
        return "https://od-api.oxforddictionaries.com:443/api/v1/inflections/" + language + "/" + word_id;
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager
                = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        assert connectivityManager != null;
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    private class CallbackTask extends AsyncTask<String, Integer, String> {

        int wid;

        @Override
        protected String doInBackground(String... params) {

            //TODO: replace with your own app id and app key
            final String app_id = "3392c3ec";
            final String app_key = "e8ec35952d83b719d431615daef61f47";
            try {
                URL url = new URL(params[0]);
                wid = Integer.parseInt(params[1]);
                HttpsURLConnection urlConnection = (HttpsURLConnection) url.openConnection();
                urlConnection.setRequestProperty("Accept","application/json");
                urlConnection.setRequestProperty("app_id",app_id);
                urlConnection.setRequestProperty("app_key",app_key);

                // read the output from the server
                BufferedReader reader = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
                StringBuilder stringBuilder = new StringBuilder();

                String line;
                while ((line = reader.readLine()) != null) {
                    stringBuilder.append(line).append("\n");
                }

                return stringBuilder.toString();

            }
            catch (Exception e) {
                e.printStackTrace();
                return e.toString();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            try {
                StringBuilder types = new StringBuilder();

                JSONObject js = new JSONObject(result);
                JSONArray results = js.getJSONArray("results");
                for (int i = 0; i < results.length(); i++) {
                    JSONObject lentries = results.getJSONObject(i);
                    JSONArray la = lentries.getJSONArray("lexicalEntries");

                    for (int j = 0; j < la.length(); j++) {
                        String r = la.getJSONObject(j).getString("lexicalCategory");
                        types.append(r).append(",");
                    }
                }
                types.deleteCharAt(types.length()-1);
                type.setText(types);
                type.setVisibility(View.VISIBLE);
                resultOfOxford = types.toString();
                List<String> typeslist = Arrays.asList(resultOfOxford.split(","));
                db.open();
                db.setTypes(wid, typeslist);
                db.close();
                System.out.println("done");
            } catch (Exception oi) {
                oi.printStackTrace();
            }
        }
    }
}
