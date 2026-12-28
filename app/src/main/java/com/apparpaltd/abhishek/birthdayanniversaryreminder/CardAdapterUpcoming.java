package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.provider.Telephony;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Created by Abhishek on 6/22/2016.
 */
public class CardAdapterUpcoming extends RecyclerView.Adapter<CardAdapterUpcoming.ViewHolder> {
    List<UpcomingAndAllDto> list = new ArrayList<>();
    Context context;
    private static int ID_TAG=R.integer.key;
    CardView cardView;
    public static int i = 1;
    public static final  int MY_PERMISSIONS_REQUEST_CALL_PHONE = 14;

    public CardAdapterUpcoming(List<UpcomingAndAllDto> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.card_view_upcoming, parent, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        holder.dto = getItem(position);
        holder.cardtitle.setText(list.get(position).name);
        holder.textHiddenContact.setText(list.get(position).contactNo);
        holder.textHiddenSmsData.setText(list.get(position).smsData);

        //For custom events
        //holder.cardimage.setImageResource(list.get(position).imageId);
        String occasion = list.get(position).occasion;
        String date = list.get(position).date;
        int imageId=0;
        boolean showTurnText=false;
        String turnTextPrefix="";
        String textUp="",textDown="";
        if("No event added".equalsIgnoreCase(occasion)){
            imageId=R.drawable.add;
            showTurnText = false;
            holder.wishLinearLayout.setVisibility(View.GONE);
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams)holder.linearLayoutAllContent.getLayoutParams();
            params.setMargins(8, 8, 8, 20);
            holder.linearLayoutAllContent.setLayoutParams(params);
        }else{
            if("No upcoming Event".equalsIgnoreCase(occasion)){
                imageId=R.drawable.traking;
                holder.wishLinearLayout.setVisibility(View.GONE);
                LinearLayout.LayoutParams params = (LinearLayout.LayoutParams)holder.linearLayoutAllContent.getLayoutParams();
                params.setMargins(8, 8, 8, 20);
                holder.linearLayoutAllContent.setLayoutParams(params);
                showTurnText = false;
            }else {
                if("Birthday".equalsIgnoreCase(occasion)){
                    imageId=R.drawable.birthday;
                    showTurnText=true;
                    turnTextPrefix = "turns";
                }else{
                    if("Anniversary".equalsIgnoreCase(occasion)) {
                        imageId=R.drawable.anniversary;
                        showTurnText=true;
                        turnTextPrefix = "completes";
                    }else{
                        imageId=R.drawable.custom;
                        holder.customEvent.setVisibility(View.VISIBLE);
                        holder.customEvent.setText(occasion);
                        showTurnText = false;
                    }
                }
                //Copy from UpcomingEventsFragment and paste
                int noOfDays = list.get(position).noOfDays;
                if(0==noOfDays){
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
                }
            }
        }

        holder.cardimage.setImageResource(imageId);
        holder.cardDate.setText(date);

        String[] dateArray = date.split("-");
        String turnText="";
        Calendar cal = Calendar.getInstance();
        if(showTurnText){
            //if(null==list.get(position).year || "".equalsIgnoreCase(list.get(position).year) || "0".equalsIgnoreCase(list.get(position).year)){
            if(dateArray.length<=2){
                turnText="";
            }else{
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
                turnText=turnTextPrefix+" "+ageCount;
            }
        }else{
            turnText="";
        }

        System.out.println("Year turnText "+turnText+ " | "+showTurnText);
        if(!"".equalsIgnoreCase(turnText)){
            holder.customEvent.setVisibility(View.VISIBLE);
            holder.customEvent.setText(turnText);
        }

        holder.textUp.setText(textUp);
        holder.textDown.setText(textDown);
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
        TextView cardtitle,cardDate,textUp,textDown,textHiddenContact,textHiddenSmsData;
        //For custom events
        TextView customEvent;

        LinearLayout linearLayoutAllContent,wishLinearLayout;
        ImageButton btnCall,btnWhatsApp,btnSMS;

        UpcomingAndAllDto dto;

        public ViewHolder(View itemView) {
            super(itemView);
            //itemView.setOnClickListener(this);
            cardimage = (ImageView) itemView.findViewById(R.id.cardimage);
            cardtitle = (TextView) itemView.findViewById(R.id.cardtitle);
            cardDate = (TextView)itemView.findViewById(R.id.cardDate);
            textUp = (TextView)itemView.findViewById(R.id.textUp);
            textDown = (TextView)itemView.findViewById(R.id.textDown);
            cardView = (CardView)itemView.findViewById(R.id.card_view);
            customEvent = (TextView)itemView.findViewById(R.id.cardCustomEvent);

            linearLayoutAllContent = (LinearLayout)itemView.findViewById(R.id.linearLayoutAllContent);
            wishLinearLayout = (LinearLayout)itemView.findViewById(R.id.wishLinearLayout);
            btnCall = (ImageButton)itemView.findViewById(R.id.btnCall);
            btnWhatsApp = (ImageButton)itemView.findViewById(R.id.btnWhatsApp);
            btnSMS = (ImageButton)itemView.findViewById(R.id.btnSMS);
            textHiddenContact = (TextView)itemView.findViewById(R.id.textHiddenContact);
            textHiddenSmsData = (TextView)itemView.findViewById(R.id.textHiddenSmsData);

            btnCall.setColorFilter(context.getResources().getColor(R.color.blue));
            btnSMS.setColorFilter(context.getResources().getColor(R.color.blue));
            btnWhatsApp.setColorFilter(context.getResources().getColor(R.color.blue));


            linearLayoutAllContent.setOnClickListener(this);
            /*cardimage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(context,"Hello Image",Toast.LENGTH_LONG).show();
                }
            });*/

            btnCall.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    //Toast.makeText(context,textHiddenContact.getText(),Toast.LENGTH_LONG).show();
                    final String contactNo = textHiddenContact.getText().toString();
                    /*Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:"+contactNo));
                    context.startActivity(intent);*/

                    if ("".equalsIgnoreCase(contactNo) || contactNo == null) {
                        try {
                            Intent i = new Intent();
                            i.setComponent(new ComponentName("com.android.contacts", "com.android.contacts.DialtactsContactsEntryActivity"));
                            i.setAction("android.intent.action.MAIN");
                            i.addCategory("android.intent.category.LAUNCHER");
                            i.addCategory("android.intent.category.DEFAULT");
                            context.startActivity(i);
                        }catch(Exception e){
                            Intent i1 = new Intent();
                            i1.setAction(Intent.ACTION_VIEW);
                            i1.setData(Uri.parse("content://contacts/people/"));
                            context.startActivity(i1);
                        }
                        Toast.makeText(context, "Contact not saved, Please select and call", Toast.LENGTH_LONG).show();
                    } else {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE)
                                != PackageManager.PERMISSION_GRANTED) {
                            AlertDialog.Builder alert_builder = new AlertDialog.Builder(context);
                            alert_builder.setTitle("Call Permission Required");
                            alert_builder.setMessage("To make direct calls from the app, Call Phone permission is required.\n\n" +
                                    "• Tap 'Grant' to request permission.\n" +
                                    "• Tap 'App Settings' if permission was disabled.\n" +
                                    "• Tap 'Use Dialer' to open phone dialer instead.")
                                    .setCancelable(true)
                                    .setPositiveButton("Grant", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            ActivityCompat.requestPermissions((Activity) context,
                                                    new String[]{Manifest.permission.CALL_PHONE},
                                                    MY_PERMISSIONS_REQUEST_CALL_PHONE);
                                        }
                                    })
                                    .setNeutralButton("App Settings", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            try {
                                                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                                Uri uri = Uri.fromParts("package", context.getPackageName(), null);
                                                intent.setData(uri);
                                                context.startActivity(intent);
                                            } catch (Exception e) {
                                                Toast.makeText(context, "Unable to open settings", Toast.LENGTH_SHORT).show();
                                            }
                                        }
                                    })
                                    .setNegativeButton("Use Dialer", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            dialog.dismiss();
                                            Intent intent = new Intent(Intent.ACTION_DIAL);
                                            intent.setData(Uri.parse("tel:" + contactNo));
                                            context.startActivity(intent);
                                        }
                                    });
                            AlertDialog alert = alert_builder.create();
                            alert.show();
                        } else {
                            Intent callIntent = new Intent(Intent.ACTION_CALL);
                            callIntent.setData(Uri.parse("tel:" + contactNo));
                            context.startActivity(callIntent);
                        }
                    }
                }
            });

            btnWhatsApp.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String smsData = textHiddenSmsData.getText().toString();
                    String contactNo = textHiddenContact.getText().toString();
                    String cleanContactNo = contactNo != null ? contactNo.replace("+", "").replace(" ", "").trim() : "";
                    String message = (smsData != null && !smsData.isEmpty()) ? smsData : ".";
                    PackageManager pm = context.getPackageManager();
                    try {
                        pm.getPackageInfo("com.whatsapp", PackageManager.GET_META_DATA);
                        Intent waIntent;
                        if (!cleanContactNo.isEmpty()) {
                            String url = "https://api.whatsapp.com/send?phone=" + cleanContactNo + "&text=" + Uri.encode(message);
                            waIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        } else {
                            waIntent = new Intent(Intent.ACTION_SEND);
                            waIntent.setType("text/plain");
                            waIntent.putExtra(Intent.EXTRA_TEXT, message);
                            waIntent.setPackage("com.whatsapp");
                        }
                        context.startActivity(waIntent);
                    } catch (PackageManager.NameNotFoundException e) {
                        Toast.makeText(context, "WhatsApp not Installed", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Intent waIntent = new Intent(Intent.ACTION_SEND);
                        waIntent.setType("text/plain");
                        waIntent.putExtra(Intent.EXTRA_TEXT, message);
                        waIntent.setPackage("com.whatsapp");
                        try {
                            context.startActivity(waIntent);
                        } catch (Exception ex) {
                            Toast.makeText(context, "Unable to open WhatsApp", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });

            btnSMS.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String smsData = textHiddenSmsData.getText().toString();
                    String contactNo = textHiddenContact.getText().toString();
                    Uri uri = Uri.parse("sms:"+contactNo);
                    Intent intent = new Intent();
                    intent.setData(uri);
                    intent.putExtra(Intent.EXTRA_TEXT, "extra text");
                    intent.putExtra("sms_body",smsData);
                    intent.putExtra("address",contactNo);

                    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                        intent.setAction(Intent.ACTION_SENDTO);
                        String defaultSmsPackageName = Telephony.Sms.getDefaultSmsPackage(context);
                        if(defaultSmsPackageName != null) {
                            intent.setPackage(defaultSmsPackageName);
                        }
                    } else {
                        intent.setAction(Intent.ACTION_VIEW);
                        intent.setType("vnd.android-dir/mms-sms");
                    }
                    context.startActivity(intent);
                }
            });

        }

        @Override
        public void onClick(View v) {
            if("No upcoming Event".equalsIgnoreCase(cardtitle.getText().toString())|| "No event added".equalsIgnoreCase(cardtitle.getText().toString())){
                if("No event added".equalsIgnoreCase(cardtitle.getText().toString())){
                    Intent intent = new Intent(context,MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    intent.putExtra("AddNewItemFlag",0);
                    context.startActivity(intent);
                }
            }else {
                String value = cardimage.getTag(ID_TAG).toString();
                int id = Integer.parseInt(value);
                String occasion = "";
                if (id == R.drawable.birthday) {
                    occasion = "Birthday";
                } else {
                    if (id == R.drawable.anniversary) {
                        occasion = "Anniversary";
                    }else{
                        occasion = customEvent.getText().toString();
                    }
                }
                Intent intent = new Intent(context, Detail.class);
                intent.putExtra("occasion", occasion);
                intent.putExtra("name", cardtitle.getText().toString());
                intent.putExtra("date", cardDate.getText().toString());
                context.startActivity(intent);
            }
            //Toast.makeText(context,"Working : "+getPosition()+" CardTitle : "+cardtitle.getText().toString()+" ImageID : "+occasion+" Date : "+cardDate.getText().toString(),Toast.LENGTH_LONG).show();
        }
    }

    public void filterList(List<UpcomingAndAllDto> filterdList) {
        this.list = filterdList;
        notifyDataSetChanged();
    }
}
