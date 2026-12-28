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
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 */
public class UpcomingEventsFragment extends Fragment {

    DataBaseHelper myDbh;
    TextView src1,src2,src3;
    TableLayout t1;
    TableRow tr;
    Common common;
    int month_x,day_x;
    public static int i = 1;
    Context context;
    RecyclerView recyclerView;
    CardAdapterUpcoming adapter;
    List<UpcomingAndAllDto> list;

    //for adds
    private AdView mAdView;
    private Button btnFullscreenAd;

    public UpcomingEventsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view =  inflater.inflate(R.layout.fragment_upcoming_events, container, false);
        myDbh = new DataBaseHelper(getActivity());
        final Calendar cal = Calendar.getInstance();
        month_x = cal.get(Calendar.MONTH)+1;
        day_x = cal.get(Calendar.DAY_OF_MONTH);
        //t1 = (TableLayout)view.findViewById(R.id.tableLayout1);
        common = new Common();
        GradientDrawable gd=new GradientDrawable();
        gd.setStroke(0, Color.WHITE);
        //t1.setBackgroundDrawable(gd);
        /*t1.setColumnStretchable(0, true);
        t1.setColumnStretchable(1,true);
        t1.setColumnStretchable(2, true);*/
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
        viewAllUpcomingData();
        adapter = new CardAdapterUpcoming(list,context);
        recyclerView.setAdapter(adapter);
    }

    public void viewAllUpcomingData(){
        Cursor cursor = myDbh.viewUpcomingdata(day_x, month_x);
        //System.out.println("Count in upcoming events = "+cursor.getCount());
        if(cursor.getCount()==0){
            Cursor cursor1 = myDbh.viewdata();
            list = new ArrayList<>();
            if(0==cursor1.getCount()){
                //list.add(new UpcomingAndAllDto("No event added","Add new events", R.drawable.add));..
                list.add(new UpcomingAndAllDto("No event added","Click to add new events", "No event added"));
            }else {
                /*int nextMonth;
                if (12 == month_x) {
                    nextMonth = 1;
                } else {
                    nextMonth = month_x + 1;
                }
                 till " + day_x + " " + common.getMonth(nextMonth)*/
                //list.add(new UpcomingAndAllDto("No upcoming Event", "Keep Tracking", R.drawable.traking));
                list.add(new UpcomingAndAllDto("No upcoming Event", "Keep Tracking", "No upcoming Event"));
            }
            //Toast.makeText(context, "No data found", Toast.LENGTH_SHORT).show();
        }
        else{
            list = new ArrayList<>();
            String occasion,name,date,month,textUp,textDown,contactNo,smsData;
            int day,mnth,noOfDays;
            while(cursor.moveToNext()){
                occasion=cursor.getString(0);
                name=cursor.getString(1);
                day = cursor.getInt(3);
                mnth = cursor.getInt(4);
                contactNo=cursor.getString(9);
                smsData=cursor.getString(11);
                noOfDays = common.noOfDays(day, mnth);
                //System.out.println("smsData : "+smsData);
                /*if(0==noOfDays){
                    textUp="Today";
                    textDown="";
                }else {
                    if (1==noOfDays){
                        textUp="Tomorrow";
                        textDown="";
                    }
                    else {
                        textUp = noOfDays+" Days";
                        textDown ="To Go";
                    }
                }*/
                month = common.getMonth(mnth);
                //date = day+"-"+month;
                date =  cursor.getString(2);
                //list.add(new UpcomingAndAllDto(name,date, occasion,textUp,textDown));
                list.add(new UpcomingAndAllDto(name, date, occasion, noOfDays, contactNo, smsData));
                /*if("Birthday".equalsIgnoreCase(occasion)){
                    list.add(new UpcomingAndAllDto(name,date, R.drawable.birthday,textUp,textDown));
                }else{
                    if("Anniversary".equalsIgnoreCase(occasion)) {
                        list.add(new UpcomingAndAllDto(name, date, R.drawable.anniversary, textUp, textDown));
                    }else{
                        list.add(new UpcomingAndAllDto(name, date, R.drawable.custom, textUp, textDown));
                    }
                }*/
            }
            Collections.sort(list);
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
