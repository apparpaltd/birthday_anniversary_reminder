package com.apparpaltd.abhishek.birthdayanniversaryreminder;


import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;

import java.util.ArrayList;
import java.util.List;


/**
 * A simple {@link Fragment} subclass.
 */
public class ViewAllEventsFragment extends Fragment {

    DataBaseHelper myDbh;
    TextView src1,src2,src3;
    TableLayout t1,tHeader;
    TableRow tr;
    Common common;
    Context context;
    public static int i = 1;
    RecyclerView recyclerView;
    CardAdapter adapter;
    List<UpcomingAndAllDto> list=  new ArrayList<>();

    //for adds
    private AdView mAdView;
    private Button btnFullscreenAd;

    public ViewAllEventsFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_view_all_events, container, false);
        myDbh = new DataBaseHelper(getActivity());
        //t1 = (TableLayout)view.findViewById(R.id.tableLayout);
        //tHeader = (TableLayout)view.findViewById(R.id.tableLayoutHeader);
        common = new Common();
        GradientDrawable gd=new GradientDrawable();
        gd.setStroke(0, Color.WHITE);
        //tHeader.setBackgroundDrawable(gd);
        //t1.setBackgroundDrawable(gd);
        context = getActivity();

        //mAdView = (AdView) view.findViewById(R.id.adView);

        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        /*AdRequest adRequest = new AdRequest.Builder()
                .build();
        mAdView.loadAd(adRequest);*/

        recyclerView=(RecyclerView)view.findViewById(R.id.cardList);
        LinearLayoutManager llm = new LinearLayoutManager(context);
        llm.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(llm);
        recyclerView.setHasFixedSize(true);
        list =  new ArrayList<>();
        viewAllData();
        adapter = new CardAdapter(list,context);
        recyclerView.setAdapter(adapter);
    }

    public void viewAllData(){
        Cursor cursor = myDbh.viewdata();
        GradientDrawable gd=new GradientDrawable();
        gd.setStroke(2, Color.BLACK);
        // gd.setGradientCenter(0.f, 1.f);
        //gd.setLevel(2);

        /*TableLayout.LayoutParams abc = new TableLayout.LayoutParams();
        abc.setMargins(0, 10, 0, 10);*/

        //System.out.println("Count in all events = " + cursor.getCount());
        if(cursor.getCount()==0){
            list = new ArrayList<>();
            //list.add(new UpcomingAndAllDto("No event added","Add new events", R.drawable.add));
            list.add(new UpcomingAndAllDto("No event added","Click to add new events", "No event added"));
            //Toast.makeText(context, "No data found", Toast.LENGTH_SHORT).show();
        }
        else{
            list = new ArrayList<>();
            String occasion,name,date,day,month,year;
            int lastMonth=0, currentMonth =0;
            while(cursor.moveToNext()){
                occasion=cursor.getString(0);
                name=cursor.getString(1);
                //day = cursor.getInt(3)+"";
                //month = common.getMonth(cursor.getInt(4));
                //date = day+"-"+month;
                date = cursor.getString(2);
                String[] dateArray = date.split("-");
                try {
                    currentMonth = common.getMonthInInt(dateArray[1]);

                    if(lastMonth != currentMonth){
                        lastMonth = currentMonth;
                        list.add(new UpcomingAndAllDto("Month_Addition",date, currentMonth+""));
                    }
                }catch (Exception e){

                }

                list.add(new UpcomingAndAllDto(name,date, occasion));
                /*if("Birthday".equalsIgnoreCase(occasion)){
                    list.add(new UpcomingAndAllDto(name,date, R.drawable.birthday));
                }else{
                    if("Anniversary".equalsIgnoreCase(occasion)) {
                        list.add(new UpcomingAndAllDto(name, date, R.drawable.anniversary));
                    }else{
                        list.add(new UpcomingAndAllDto(name, date, R.drawable.custom));
                    }
                }*/
            }
        }
    }
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        //super.onActivityResult(requestCode, resultCode, data);
    }

    void filter(String text) {
        //new array list that will hold the filtered data
        List<UpcomingAndAllDto> filterdList = new ArrayList<>();

        //looping through existing elements
        for (UpcomingAndAllDto f : list) {
            //if the existing elements contains the search input
            if (f.getName().toLowerCase().contains(text.toLowerCase())) {
                //adding the element to filtered list
                filterdList.add(f);
            }
        }

        //calling a method of the adapter class and passing the filtered list
        adapter.filterList(filterdList);
    }
}