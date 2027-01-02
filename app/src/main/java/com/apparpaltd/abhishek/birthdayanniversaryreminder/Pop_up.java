package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

public class Pop_up extends AppCompatActivity {

    Button cancel,btmClose,btmImport,btmAdd;
    TextView textView;
    ImageButton imgBtnImport,imgBtnAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pop_up);

        cancel=(Button)findViewById(R.id.btnCancel);
        btmClose = (Button)findViewById(R.id.btmClosePopUp);
        textView = (TextView)findViewById(R.id.textView);
        btmImport = (Button)findViewById(R.id.btmImportPopUp);
        btmAdd = (Button)findViewById(R.id.btmAddPopUp);
        imgBtnImport = (ImageButton)findViewById(R.id.imgBtmImportPopUp);
        imgBtnAdd = (ImageButton)findViewById(R.id.imgBtmAddPopUp);

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);

        int width = dm.widthPixels;
        int height = dm.heightPixels;

        getWindow().setLayout((int)(width*0.9),(int)(height*0.9));

        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btmClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btmImport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /*Intent intent = new Intent(Pop_up.this,MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra("popUpImport","Yes");
                startActivity(intent);
                finish();*/
                Intent intent = new Intent();
                intent.putExtra("popUpFlag","Import");
                setResult(RESULT_OK, intent);
                finish();
            }
        });

        btmAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               /* Intent intent = new Intent(Pop_up.this,MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra("AddNewItemFlag", 0);
                startActivity(intent);
                finish();*/
                Intent intent = new Intent();
                intent.putExtra("popUpFlag","Add");
                setResult(RESULT_OK, intent);
                finish();
            }
        });

        imgBtnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                intent.putExtra("popUpFlag","Add");
                setResult(RESULT_OK, intent);
                finish();
            }
        });

        imgBtnImport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                intent.putExtra("popUpFlag","Import");
                setResult(RESULT_OK, intent);
                finish();
            }
        });
    }
}
