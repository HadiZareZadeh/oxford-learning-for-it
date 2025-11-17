package attirant.oxfordlearning;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHandler extends SQLiteOpenHelper
{
    private Context main_context;

    private static String DB_PATH;
    private static String DB_NAME = "data.att";
    private static int DB_VERSION = 1;
    private static String DB_TBL_WORDS = "words";
    private static String DB_TBL_MEANS = "means";
    private static String DB_TBL_CONTENTS = "contents";
    private static String DB_TBL_SETTINGS = "settings";
    private static String DB_TBL_FAVORITE = "favorite";
    private static String DB_TBL_HISTORY = "history";
    private static String DB_TBL_TYPE = "types";


    private SQLiteDatabase db;

    DatabaseHandler(Context con)
    {
        super(con, DB_NAME, null, DB_VERSION);

        main_context = con;

        DB_PATH = con.getCacheDir().getPath() + "/" + DB_NAME;
    }

    @Override
    public void onCreate(SQLiteDatabase db)
    {
        /* do nothing */
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion)
    {
        /* do nothing */
    }

    private boolean dbExists()
    {
        File f = new File( DB_PATH );
        return f.exists();
    }

    private boolean copyDB()
    {
        try
        {
            FileOutputStream out = new FileOutputStream( DB_PATH );

            InputStream in = main_context.getAssets().open( DB_NAME );

            byte[] buffer = new byte[1024];
            int ch;

            while( ( ch = in.read( buffer) ) > 0 )
            {
                out.write( buffer , 0 , ch);
            }

            out.flush();
            out.close();
            in.close();

            return true;
        }
        catch( Exception e )
        {
            /* do nothing */
            return false;
        }
    }

    public void open()
    {
        if( dbExists() )
        {
            try
            {
                File temp = new File( DB_PATH );

                db = SQLiteDatabase.openDatabase(
                        temp.getAbsolutePath() , null , SQLiteDatabase.OPEN_READWRITE
                );
            }
            catch(Exception e)
            {
                /* do nothing */
            }
        }
        else
        {
            if( copyDB() )
                open();
        }
    }

    @Override
    public synchronized void close()
    {
        db.close();
    }

    private int getWid(String word)
    {
        @SuppressLint("Recycle") Cursor WordsQuery = db.rawQuery(
                "SELECT wid FROM " + DB_TBL_WORDS + " WHERE word = '" + word + "'", null
        );
        WordsQuery.moveToFirst();
        return Integer.valueOf(WordsQuery.getString(0));
    }

    public Word getWord( String word )
    {
        Word res = new Word();

        res.word = word;
        int wordId = getWid(word);
        res.wid = wordId;

        @SuppressLint("Recycle") Cursor MeansQuery = db.rawQuery(
                "SELECT mean FROM " + DB_TBL_MEANS + " WHERE wid = '" + wordId + "'", null
        );

        while(MeansQuery.moveToNext()){
            res.means.add(MeansQuery.getString(0));
        }

        @SuppressLint("Recycle") Cursor ContentQuery = db.rawQuery(
                "SELECT content FROM " + DB_TBL_CONTENTS + " WHERE wid = '" + wordId + "'",null
        );

        while (ContentQuery.moveToNext()) {
            res.contents.add(ContentQuery.getString(0));
        }

        @SuppressLint("Recycle") Cursor TypeQuery = db.rawQuery(
                "SELECT type FROM " + DB_TBL_TYPE + " WHERE wid = '" + wordId + "'",null
        );

        while (TypeQuery.moveToNext()) {
            res.types.add(TypeQuery.getString(0));
        }

        return res;
    }

    public boolean isTypesAssigned(){
        @SuppressLint("Recycle") Cursor TypeQuery = db.rawQuery(
                "SELECT type FROM " + DB_TBL_TYPE,null
        );
        return TypeQuery.moveToNext();
    }

    public void setTypes(String word, List<String> types){
        setTypes(getWid(word), types);
    }

    public void setTypes(int wordId, List<String> types){
        for (String t: types) {
            String sql = String.format("INSERT INTO %s(wid, type) VALUES ('%s', '%s')", DB_TBL_TYPE, wordId, t);
            db.execSQL(sql);
        }
    }

    public List<Word> getWords()
    {
        List<Word> res = new ArrayList<>();

        @SuppressLint("Recycle") Cursor result = db.rawQuery(
                "SELECT wid, word FROM " + DB_TBL_WORDS , null
        );

        while(result.moveToNext()){
            Word w = new Word();
            w.wid = result.getInt(0);
            w.word = result.getString(1);
            res.add(w);
        }
        return res;
    }

    public Word getWord( int Wid )
    {
        Word res = new Word();
        res.wid = Wid;
        @SuppressLint("Recycle") Cursor result = db.rawQuery(
                "SELECT word FROM " + DB_TBL_WORDS + " WHERE wid = '" + Wid + "'", null
        );
        result.moveToFirst();
        res.word = result.getString(0);
        return res;
    }

    public List<Word> getFavoriteWords(){
        List<Word> res = new ArrayList<>();

        @SuppressLint("Recycle") Cursor result = db.rawQuery(
                "SELECT wid FROM " + DB_TBL_FAVORITE , null
        );

        while(result.moveToNext()){
            int Wid = result.getInt(0);
            res.add(getWord(Wid));
        }
        return res;
    }

    public void removeFavoriteWord(int wordId){
        db.execSQL("DELETE FROM " + DB_TBL_FAVORITE + " WHERE wid ='" + wordId + "'");
    }

    public boolean isFavorite(int wordId){
        @SuppressLint("Recycle") Cursor Query = db.rawQuery(
                "SELECT * FROM " + DB_TBL_FAVORITE + " WHERE wid='" + wordId + "'",null
        );
        return Query.moveToNext();
    }

    public void setFavoriteWord(int wordId){

        String sql = String.format("INSERT INTO %s(wid) VALUES ('" + wordId + "')", DB_TBL_FAVORITE);
        db.execSQL(sql);
    }


    public List<Word> getHistoryWord(){
        List<Word> res = new ArrayList<>();

        @SuppressLint("Recycle") Cursor result = db.rawQuery(
                "SELECT wid FROM " + DB_TBL_HISTORY , null
        );

        while(result.moveToNext()){
            Word w = new Word();
            w.wid = result.getInt(0);
            w.word = getWord(w.wid).word;
            res.add(w);
        }
        return res;
    }

    public void clearHistory(){
        db.execSQL("DELETE FROM " + DB_TBL_HISTORY);
    }

    public void setHistoryWord(int wordId){
        @SuppressLint("Recycle") Cursor HistoryQuery = db.rawQuery(
                "SELECT * FROM " + DB_TBL_HISTORY + " WHERE wid='" + wordId + "'",null
        );
        if(HistoryQuery.moveToNext())
            return;
        String sql = String.format("INSERT INTO %s(wid) VALUES ('" + wordId + "')", DB_TBL_HISTORY);
        db.execSQL(sql);
    }

    public int getFontSize()
    {
        @SuppressLint("Recycle") Cursor result = db.rawQuery(
                "SELECT * FROM " + DB_TBL_SETTINGS + " WHERE key='font_size' ", null
        );

        result.moveToFirst();

        return Integer.parseInt( result.getString( 2 ) );
    }

    public boolean setFontSize( int size )
    {
        ContentValues cv = new ContentValues();
        cv.put("value", size);

        long result = db.update(
                DB_TBL_SETTINGS , cv , "key = ?" , new String[] {"font_size"}
        );

        return result >= 1;
    }
}
