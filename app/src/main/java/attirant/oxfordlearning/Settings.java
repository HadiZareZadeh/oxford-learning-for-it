package attirant.oxfordlearning;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Build;
import android.support.annotation.RequiresApi;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.PopupMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class Settings extends AppCompatActivity
{
    private DatabaseHandler db;

    private TextView txtFont;
    private SeekBar seekBar;
    int minFont = 12, fontSize;


    @SuppressLint("SetTextI18n")
    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR1)
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        db = new DatabaseHandler( getBaseContext() );
        txtFont = (TextView) findViewById(R.id.txtFontSize);
        seekBar = (SeekBar) findViewById(R.id.fontSize);

        db.open();

        fontSize = db.getFontSize();
        txtFont.setText(
                "Example"
        );
        txtFont.setTextSize( fontSize );
        seekBar.setProgress((int)((fontSize-minFont)*minFont/ 2.2));

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            int progress = 0;

            @Override
            public void onProgressChanged(SeekBar seekBar, int progresValue, boolean fromUser) {
                progress = progresValue;
                fontSize = (int)(progresValue / minFont * 2.2) + minFont ;// formula
                txtFont.setTextSize( fontSize );

                changeFontSize();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        db.close();
    }

    public void changeFontSize(){
        db.open();
        db.setFontSize(fontSize);
        db.close();
    }
}
