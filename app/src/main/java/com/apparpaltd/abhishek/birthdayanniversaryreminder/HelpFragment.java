package com.apparpaltd.abhishek.birthdayanniversaryreminder;


import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;


/**
 * A simple {@link Fragment} subclass.
 */
public class HelpFragment extends Fragment {

    Button btnOpenWhiteList,btnViewDateSteps,btnSendEmail,btnNotAbleToImportFromSDCard;

    public HelpFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_help, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        btnOpenWhiteList = (Button)view.findViewById(R.id.btnOpenWhiteList);
        btnViewDateSteps = (Button)view.findViewById(R.id.btnViewDateSteps);
        btnSendEmail = (Button)view.findViewById(R.id.btnSendEmail);
        btnNotAbleToImportFromSDCard = (Button)view.findViewById(R.id.btnNotAbleToImportFromSDCard);

        if(Build.VERSION.SDK_INT<Build.VERSION_CODES.M){
            btnOpenWhiteList.setEnabled(false);
        }

        btnOpenWhiteList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                //intent.setData(Uri.parse("package:PUT_YOUR_PACKAGE_NAME_HERE"));
                getActivity().startActivity(intent);
            }
        });

        btnViewDateSteps.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Uri uriUrl = Uri.parse("https://drive.google.com/open?id=1QHTphIH14WFFbZixIj6y7VK8Il1kA-oT");
                Intent launchBrowser = new Intent(Intent.ACTION_VIEW, uriUrl);
                startActivity(launchBrowser);
            }
        });

        btnSendEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                Uri data = Uri.parse("mailto:apparpaltd@gmail.com?subject=&body=");
                intent.setData(data);
                startActivity(intent);
            }
        });

        btnNotAbleToImportFromSDCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Uri uriUrl = Uri.parse("https://drive.google.com/open?id=1HXvxD9X5hjtGUg2Su6l7y70NYuIW0sf_");
                Intent launchBrowser = new Intent(Intent.ACTION_VIEW, uriUrl);
                startActivity(launchBrowser);
            }
        });
    }
}
