package attirant.oxfordlearning;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.design.widget.BottomNavigationView;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.app.AppCompatDelegate;
import android.text.Editable;
import android.text.Html;
import android.text.Spannable;
import android.text.TextPaint;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.URLSpan;
import android.text.style.UnderlineSpan;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

public class Main extends AppCompatActivity {

    /**
     * The {@link android.support.v4.view.PagerAdapter} that will provide
     * fragments for each of the sections. We use a
     * {@link FragmentPagerAdapter} derivative, which will keep every
     * loaded fragment in memory. If this becomes too memory intensive, it
     * may be best to switch to a
     * {@link android.support.v4.app.FragmentStatePagerAdapter}.
     */
    private Main.SectionsPagerAdapter mSectionsPagerAdapter;

    /**
     * The {@link ViewPager} that will host the section contents.
     */
    private ViewPager mViewPager;

    public static List<Word> favoritewordslist;
    public static int lastFavoritewordslistLength;
    public static DatabaseHandler db;
    public static ListView favoritelistView;
    public static ListView wordslistView;
    public static MenuItem prevMenuItem;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        simulateDayNight(0);
        //useSystemModeNight();

        setContentView(R.layout.activity_main);

        final BottomNavigationView navigation = (BottomNavigationView) findViewById(R.id.navigation);
        db = new DatabaseHandler(getApplicationContext());

        // Create the adapter that will return a fragment for each of the three
        // primary sections of the activity.
        mSectionsPagerAdapter = new Main.SectionsPagerAdapter(getSupportFragmentManager());

        // Set up the ViewPager with the sections adapter.
        mViewPager = (ViewPager) findViewById(R.id.container);
        mViewPager.setAdapter(mSectionsPagerAdapter);

        mViewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                if (prevMenuItem != null) {
                    prevMenuItem.setChecked(false);
                }
                else
                {
                    navigation.getMenu().getItem(0).setChecked(false);
                }

                navigation.getMenu().getItem(position).setChecked(true);
                prevMenuItem = navigation.getMenu().getItem(position);
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });

        navigation.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {

            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                try {
                    switch (item.getItemId()) {
                        case R.id.navigation_dictionary:
                            mViewPager.setCurrentItem(0);
                            return true;
                        case R.id.navigation_favorite:
                            mViewPager.setCurrentItem(1);
                            return true;
                        case R.id.navigation_about_us:
                            mViewPager.setCurrentItem(2);
                            return true;
                    }
                }catch (Exception ee){
                    System.out.println(ee.getMessage());
                }
                return false;
            }
        });
    }

    void useSystemModeNight(){
        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    void simulateDayNight(int currentSetting) {
        final int DAY = 0;
        final int NIGHT = 1;
        final int FOLLOW_SYSTEM = 3;

        int currentNightMode = getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        if (currentSetting == DAY && currentNightMode != Configuration.UI_MODE_NIGHT_NO) {
            AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_NO);
        } else if (currentSetting == NIGHT && currentNightMode != Configuration.UI_MODE_NIGHT_YES) {
            AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_YES);
        } else if (currentSetting == FOLLOW_SYSTEM) {
            AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main2, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            Intent i = new Intent(getApplicationContext(), Settings.class);
            startActivity(i);
            return true;
        }else if(id == R.id.action_history){
            Intent i = new Intent(getApplicationContext(), History.class);
            startActivity(i);
            return true;
        }else if(id == R.id.action_feedback){
            final EditText input = new EditText(getApplicationContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT);
            lp.leftMargin = convertPixelsToDp(5, getApplicationContext());
            lp.rightMargin = convertPixelsToDp(5, getApplicationContext());
            input.setLayoutParams(lp);


            new AlertDialog.Builder(this)
                    .setTitle("Feedback")
                    .setView(input)
                    .setPositiveButton("Send", new DialogInterface.OnClickListener()
                    {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            if(!input.getText().toString().trim().isEmpty()) {
                                sendEmail(input.getText().toString().trim());
                                Toast.makeText(getApplicationContext(), R.string.feedback_sent_message, Toast.LENGTH_LONG).show();
                            }
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }

        return super.onOptionsItemSelected(item);
    }

    public static int convertPixelsToDp(float px, Context context){
        Resources resources = context.getResources();
        DisplayMetrics metrics = resources.getDisplayMetrics();
        return (int)(px / (metrics.densityDpi / 160f));
    }

    public final void sendEmail(final String message){
        new Thread(new Runnable() {
            public void run() {
                try {
                    GMailSender sender = new GMailSender(
                            getString(R.string.senderEmail),
                            "ashkan1996");
                    sender.sendMail(
                            getString(R.string.app_name),
                            message,
                            getString(R.string.senderEmail),
                            getString(R.string.my_email)
                    );
                } catch (Exception e) {
                    Toast.makeText(getApplicationContext(),"Error",Toast.LENGTH_LONG).show();
                }
            }
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        db.open();
        favoritewordslist = db.getFavoriteWords();
        db.close();
        if(favoritelistView != null && lastFavoritewordslistLength != favoritewordslist.size()){
            lastFavoritewordslistLength = favoritewordslist.size();
            List<String> words = new ArrayList<>();
            for (Word w : favoritewordslist) {
                words.add(w.word);
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(getApplicationContext(),
                    android.R.layout.simple_list_item_1, android.R.id.text1, words);
            favoritelistView.setAdapter(adapter);
        }
        /*if(wordslistView != null){
            List<Word> wordslist;
            db.open();
            wordslist = db.getWords();
            db.close();
            Collections.sort(wordslist);
            List<String> words = new ArrayList<>();
            for (Word w:wordslist) {
                words.add(w.word);
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(getApplicationContext(),
                    android.R.layout.simple_list_item_1, android.R.id.text1, words);
            wordslistView.setAdapter(adapter);
        }*/
    }


    /**
     * A placeholder fragment containing a simple view.
     */
    public static class PlaceholderFragment extends Fragment {
        /**
         * The fragment argument representing the section number for this
         * fragment.
         */
        private static final String ARG_SECTION_NUMBER = "section_number";

        public PlaceholderFragment() {
        }

        /**
         * Returns a new instance of this fragment for the given section
         * number.
         */
        public static Main.PlaceholderFragment newInstance(int sectionNumber) {
            Main.PlaceholderFragment fragment = new Main.PlaceholderFragment();
            Bundle args = new Bundle();
            args.putInt(ARG_SECTION_NUMBER, sectionNumber);
            fragment.setArguments(args);
            return fragment;
        }


        @Override
        public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                                 Bundle savedInstanceState) {

            int n = getArguments().getInt(ARG_SECTION_NUMBER);
            if(n == 1) {
                final View res = inflater.inflate(R.layout.activity_dic, container, false);

                final List<String> words = new ArrayList<>();

                wordslistView = (ListView) res.findViewById(R.id.WordsList);
                final EditText SearchText = (EditText) res.findViewById(R.id.SearchText);

                List<Word> wordslist;
                db.open();
                wordslist = db.getWords();
                db.close();
                Collections.sort(wordslist);

                for (Word w:wordslist) {
                    words.add(w.word);
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<String>(res.getContext(),
                        android.R.layout.simple_list_item_1, android.R.id.text1, words);
                wordslistView.setAdapter(adapter);
                wordslistView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view,int position, long id) {

                        String itemValue = (String) wordslistView.getItemAtPosition(position);
                        Intent intent = new Intent(res.getContext(), wordActivity.class);
                        db.open();
                        intent.putExtra("WORD", itemValue);
                        db.close();
                        startActivity(intent);
                    }
                });


                SearchText.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                        String text = SearchText.getText().toString();
                        if(text.isEmpty()) {
                            wordslistView.setAdapter(new ArrayAdapter<String>(res.getContext(), android.R.layout.simple_list_item_1, android.R.id.text1, words));
                        }else{
                            List<String> item_searched = new ArrayList<>();
                            for (String s : words) {
                                if (s.toLowerCase().contains(text.toLowerCase())) {
                                    item_searched.add(s);
                                }
                            }
                            wordslistView.setAdapter(new ArrayAdapter<String>(res.getContext(), android.R.layout.simple_list_item_1, android.R.id.text1, item_searched));
                        }
                    }

                    @Override
                    public void afterTextChanged(Editable editable) {

                    }
                });

                return res;

            }else if(n == 2) {
                final View res = inflater.inflate(R.layout.activity_dic, container, false);

                final List<String> words = new ArrayList<>();
                final ListView listView = (ListView) res.findViewById(R.id.WordsList);
                favoritelistView = listView;
                final EditText SearchText = (EditText) res.findViewById(R.id.SearchText);

                db.open();
                favoritewordslist = db.getFavoriteWords();
                db.close();
                Collections.sort(favoritewordslist);
                lastFavoritewordslistLength = favoritewordslist.size();

                for (Word w:favoritewordslist) {
                    words.add(w.word);
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<String>(res.getContext(),
                        android.R.layout.simple_list_item_1, android.R.id.text1, words);
                listView.setAdapter(adapter);

                listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view,int position, long id) {

                        String itemValue = (String) listView.getItemAtPosition(position);
                        Intent intent = new Intent(res.getContext(), wordActivity.class);
                        db.open();
                        intent.putExtra("WORD", itemValue);
                        db.close();
                        startActivity(intent);
                    }
                });

                SearchText.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                        String text = SearchText.getText().toString().trim();
                        if(text.isEmpty()) {
                            listView.setAdapter(new ArrayAdapter<String>(res.getContext(), android.R.layout.simple_list_item_1, android.R.id.text1, words));
                        }else{
                            List<String> item_searched = new ArrayList<>();
                            for (String s : words) {
                                if (s.toLowerCase().contains(text.toLowerCase())) {
                                    item_searched.add(s);
                                }
                            }
                            listView.setAdapter(new ArrayAdapter<String>(res.getContext(), android.R.layout.simple_list_item_1, android.R.id.text1, item_searched));
                        }
                    }

                    @Override
                    public void afterTextChanged(Editable editable) {

                    }
                });
                return res;
            }else if(n == 3) {
                /*View res = inflater.inflate(R.layout.activity_about_us, container, false);
                TextView AboutUsProgrammer = (TextView) res.findViewById(R.id.AboutUsProgrammer);
                Spannable s = (Spannable) Html.fromHtml(getText(R.string.about_us_programmer).toString());
                for (URLSpan u: s.getSpans(0, s.length(), URLSpan.class)) {
                    s.setSpan(new UnderlineSpan() {
                        public void updateDrawState(TextPaint tp) {
                            tp.setUnderlineText(false);
                        }
                    }, s.getSpanStart(u), s.getSpanEnd(u), 0);
                }
                AboutUsProgrammer.setMovementMethod(LinkMovementMethod.getInstance());
                AboutUsProgrammer.setText(s);
                return res;
                */
                Element adsElement = new Element();
                adsElement.setTitle("Advertise with us");

                View aboutPage = new AboutPage(getContext())
                        .isRTL(false)
                        .setImage(R.drawable.ic_luancher)
                        .addItem(new Element().setTitle(getString(R.string.app_version)))
                        .addGroup("Connect with us")
                        .addEmail(getString(R.string.my_email))
                        .addFacebook("hadi.zare.zadehh")
                        .addTwitter("hadizarezadeh")
                        .addPlayStore("attirant.oxfordlearning")
                        .addBazarStore("attirant.oxfordlearning")
                        .addInstagram("hadi.zare.zadeh")
                        .addItem(getCopyRightsElement())
                        .create();

                return aboutPage;
            }

            return null;
        }



        Element getCopyRightsElement() {
            Element copyRightsElement = new Element();
            final String copyrights = String.format(getString(R.string.copy_right), Calendar.getInstance().get(Calendar.YEAR));
            copyRightsElement.setTitle(copyrights);
            copyRightsElement.setIconDrawable(R.drawable.about_icon_copy_right);
            copyRightsElement.setIconTint(R.color.about_background_color);
            copyRightsElement.setIconNightTint(android.R.color.white);
            copyRightsElement.setGravity(Gravity.CENTER);
            copyRightsElement.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(getContext(), copyrights, Toast.LENGTH_SHORT).show();
                }
            });
            return copyRightsElement;
        }



    }




    /**
     * A {@link FragmentPagerAdapter} that returns a fragment corresponding to
     * one of the sections/tabs/pages.
     */
    public class SectionsPagerAdapter extends FragmentPagerAdapter {

        public SectionsPagerAdapter(FragmentManager fm) {
            super(fm);
        }

        @Override
        public Fragment getItem(int position) {
            // getItem is called to instantiate the fragment for the given page.
            // Return a PlaceholderFragment (defined as a static inner class below).
            return Main.PlaceholderFragment.newInstance(position + 1);
        }

        @Override
        public int getCount() {
            // Show 3 total pages.
            return 3;
        }
    }
}
