package attirant.oxfordlearning;

import android.content.Intent;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class History extends AppCompatActivity {

    DatabaseHandler db;
    List<String> words;
    ListView listView;
    List<Word> wordslist;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        db = new DatabaseHandler(getApplicationContext());
        words = new ArrayList<>();
        listView = (ListView) findViewById(R.id.WordsList);

        updateDetails();

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String itemValue = (String) listView.getItemAtPosition(position);
                Intent intent = new Intent(getApplicationContext(), wordActivity.class);
                db.open();
                intent.putExtra("WORD", itemValue);
                db.close();
                startActivity(intent);
            }
        });
    }

    private void updateDetails(){
        wordslist = null;
        words = null;
        System.gc();
        words = new ArrayList<>();
        db.open();
        wordslist = db.getHistoryWord();
        db.close();
        for (Word w:wordslist) {
            words.add(w.word);
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(getApplicationContext(),
                android.R.layout.simple_list_item_1, android.R.id.text1, words);
        listView.setAdapter(adapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_history, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_clearAll) {
            db.open();
            db.clearHistory();
            db.close();

            updateDetails();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
