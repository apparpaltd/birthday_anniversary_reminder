package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.content.Context;
import android.content.Intent;
import android.support.v7.widget.CardView;
import android.support.v7.widget.RecyclerView;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Created by Abhishek on 6/22/2016.
 */
public class CardAdapter extends RecyclerView.Adapter<CardAdapter.ViewHolder> {
    List<UpcomingAndAllDto> list = new ArrayList<>();
    Context context;
    private static int ID_TAG=R.integer.key;
    CardView cardView;
    public static int i = 1;
    Calendar cal = Calendar.getInstance();

    public CardAdapter(List<UpcomingAndAllDto> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.card_view, parent, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        holder.setIsRecyclable(false);
        holder.dto = getItem(position);
        //holder.cardtitle.setText(list.get(position).name);

        //For custom events
        //holder.cardimage.setImageResource(list.get(position).imageId);
        String name = list.get(position).name;
        String occasion = list.get(position).occasion;
        String date = list.get(position).date;

        if("Month_Addition".equalsIgnoreCase(name)){
            holder.cardtitle.setText(Common.getMonthFullName(Integer.parseInt(occasion.trim())));
            holder.cardtitle.setGravity(Gravity.LEFT);
            holder.cardtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 0);
            holder.cardtitle.setLayoutParams(lp);
            holder.customEvent.setVisibility(View.GONE);
            holder.cardimage.setVisibility(View.GONE);
            holder.cardDate.setVisibility(View.GONE);
            cardView.setCardBackgroundColor(context.getResources().getColor(R.color.mainbcg));
            cardView.setLayoutParams(lp);
            holder.textTurnsUp.setVisibility(View.GONE);
            holder.textTurnsDown.setVisibility(View.GONE);
        }else{
            holder.cardtitle.setText(name);
            int imageId=0;
            boolean showTurnText=false;
            String turnTextPrefix="";
            if("No event added".equalsIgnoreCase(occasion)){
                imageId=R.drawable.add;
                showTurnText = false;
            }else{
                if("Birthday".equalsIgnoreCase(occasion)){
                    imageId=R.drawable.birthday;
                    showTurnText=true;
                    turnTextPrefix = "turns";
                    holder.customEvent.setVisibility(View.GONE);
                    //holder.cardtitle.setText(list.get(position).name);
                }else{
                    if("Anniversary".equalsIgnoreCase(occasion)) {
                        imageId=R.drawable.anniversary;
                        showTurnText=true;
                        turnTextPrefix = "completes";
                        holder.customEvent.setVisibility(View.GONE);
                        //holder.cardtitle.setText(list.get(position).name);
                    }else{
                        imageId=R.drawable.custom;
                        //holder.cardtitle.setText(list.get(position).name+"("+occasion+")");
                        holder.customEvent.setVisibility(View.VISIBLE);
                        holder.customEvent.setText(occasion);
                        showTurnText = false;
                    }
                }
            }

            holder.cardimage.setImageResource(imageId);
            holder.cardDate.setText(date);

            String[] dateArray = date.split("-");
            String turnTextUP="",turnTextDown="";
            if(showTurnText){
                //if(null==list.get(position).year || "".equalsIgnoreCase(list.get(position).year) || "0".equalsIgnoreCase(list.get(position).year)){
                if(dateArray.length<=2){
                    turnTextUP="";
                    turnTextDown="";
                }else{
                    turnTextUP=turnTextPrefix;
                    Common common= new Common();
                    System.out.println("Year : "+ dateArray[2] + " | "+(cal.get(Calendar.MONTH)+1)+" | "+cal.get(Calendar.DAY_OF_MONTH));
                    int ageCount=(cal.get(Calendar.YEAR)-Integer.parseInt(dateArray[2]));
                    if((cal.get(Calendar.MONTH)+1-common.getMonthInInt(dateArray[1]))>0){
                        ageCount++;
                    }else{
                        if((cal.get(Calendar.MONTH)+1-common.getMonthInInt(dateArray[1]))==0 && (Integer.parseInt(dateArray[0])-cal.get(Calendar.DAY_OF_MONTH))<0){
                            ageCount++;
                        }
                    }
                    turnTextDown=ageCount+"";
                }
            }else{
                turnTextUP="";
                turnTextDown="";
            }
            holder.textTurnsUp.setText(turnTextUP);
            holder.textTurnsDown.setText(turnTextDown);

            String value = String.format("%d", imageId );
            holder.cardimage.setTag(ID_TAG, value);
            if(i%2==0){
                cardView.setCardBackgroundColor(context.getResources().getColor(R.color.tab1));
                i++;
            }else{
                cardView.setCardBackgroundColor(context.getResources().getColor(R.color.White));
                i++;
            }
        }
    }

    @Override
    public void onAttachedToRecyclerView(RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public UpcomingAndAllDto getItem(int i) {
        return list.get(i);
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener{
        ImageView cardimage;
        TextView cardtitle,cardDate;
        //For custom events
        TextView customEvent,textTurnsUp,textTurnsDown;
        UpcomingAndAllDto dto;

        public ViewHolder(View itemView) {
            super(itemView);
            itemView.setOnClickListener(this);
            cardimage = (ImageView) itemView.findViewById(R.id.cardimage);
            cardtitle = (TextView) itemView.findViewById(R.id.cardtitle);
            cardDate = (TextView)itemView.findViewById(R.id.cardDate);
            cardView = (CardView)itemView.findViewById(R.id.card_view);
            //cardimage.setOnClickListener(this);

            customEvent = (TextView)itemView.findViewById(R.id.cardCustomEvent);
            textTurnsUp = (TextView) itemView.findViewById(R.id.textTurnsUp);
            textTurnsDown = (TextView) itemView.findViewById(R.id.textTurnsDown);
        }

        @Override
        public void onClick(View v) {
            if(cardimage.getVisibility()==View.GONE){
                //Toast.makeText(context, "Visibility gone", Toast.LENGTH_LONG).show();
            }else {
                if ("No upcoming Event".equalsIgnoreCase(cardtitle.getText().toString()) || "No event added".equalsIgnoreCase(cardtitle.getText().toString())) {
                    Intent intent = new Intent(context, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    intent.putExtra("AddNewItemFlag", 0);
                    context.startActivity(intent);
                } else {
                    String value = cardimage.getTag(ID_TAG).toString();
                    int id = Integer.parseInt(value);
                    String occasion = "";
                    if (id == R.drawable.birthday) {
                        occasion = "Birthday";
                    } else {
                        if (id == R.drawable.anniversary) {
                            occasion = "Anniversary";
                        } else {
                            occasion = customEvent.getText().toString();
                        }
                    }
                    Intent intent = new Intent("com.example.abhishek.navigation_drawer.Detail");
                    intent.putExtra("occasion", occasion);
                    intent.putExtra("name", cardtitle.getText().toString());
                    intent.putExtra("date", cardDate.getText().toString());
                    context.startActivity(intent);
                }
            }
            //Toast.makeText(context,"Working : "+getPosition()+" CardTitle : "+cardtitle.getText().toString()+" ImageID : "+occasion+" Date : "+cardDate.getText().toString(),Toast.LENGTH_LONG).show();
        }
    }

    public void filterList(List<UpcomingAndAllDto> filterdList) {
        this.list = filterdList;
        notifyDataSetChanged();
    }
}
