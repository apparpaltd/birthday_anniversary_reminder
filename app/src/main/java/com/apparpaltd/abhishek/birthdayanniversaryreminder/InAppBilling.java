package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;

import java.util.List;

public class InAppBilling extends AppCompatActivity  implements PurchasesUpdatedListener {

    private static final String TAG = "InAppBilling";

    // In-app products. Currently only selling "ad removal"
    //static final String ITEM_SKU_ADREMOVAL = "android.test.purchased";
    //static final String ITEM_SKU_BARPREMIUM = "android.test.purchased";

    static final String ITEM_SKU_ADREMOVAL = "bar_addremoval";
    static final String ITEM_SKU_BARPREMIUM = "bar_premium";

    private Button buyPremiumBtn, buyAddRemovalBtn, btnCancel;
    private String mAdRemovalPrice;
    private SharedPreferences mSharedPreferences;

    private BillingClient mBillingClient;
    private String btnClicked="";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_in_app_billing);
        mSharedPreferences = getSharedPreferences("com.apparpaltd.abhishek.birthdayanniversaryreminder", MODE_PRIVATE);

        // Establish connection to billing client
        mBillingClient = BillingClient.newBuilder(InAppBilling.this).setListener(this).build();
        mBillingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(@BillingClient.BillingResponse int billingResponseCode) {
                if (billingResponseCode == BillingClient.BillingResponse.OK) {
                    System.out.println("Inside start connection success");
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                //TODO implement your own retry policy
                Toast.makeText(InAppBilling.this, "Billing Fail", Toast.LENGTH_SHORT);
                System.out.println("Inside billing connection fail");
            }
        });


        buyPremiumBtn = (Button) findViewById(R.id.buyPremiumBtn);
        buyAddRemovalBtn = (Button) findViewById(R.id.buyAddRemovalBtn);
        btnCancel = (Button) findViewById(R.id.btnCancel);

        buyPremiumBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // If user clicks the buy button, launch the billing flow for an ad removal  purchase
                // Response is handled using onPurchasesUpdated listener
                btnClicked="premium";
                BillingFlowParams flowParams = BillingFlowParams.newBuilder()
                        .setSku(ITEM_SKU_BARPREMIUM)
                        .setType(BillingClient.SkuType.INAPP)
                        .build();
                int responseCode = mBillingClient.launchBillingFlow(InAppBilling.this, flowParams);
            }
        });

        buyAddRemovalBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // If user clicks the buy button, launch the billing flow for an ad removal  purchase
                // Response is handled using onPurchasesUpdated listener
                btnClicked="addRemoval";
                BillingFlowParams flowParams = BillingFlowParams.newBuilder()
                        .setSku(ITEM_SKU_ADREMOVAL)
                        .setType(BillingClient.SkuType.INAPP)
                        .build();
                int responseCode = mBillingClient.launchBillingFlow(InAppBilling.this, flowParams);
            }
        });

        btnCancel.setOnClickListener((view)->{
            this.onBackPressed();
        });

        // Query purchases incase a user is connecting from a different device and they've already purchased the app
        queryPurchases();
        queryPrefPurchases();
    }

    private void queryPrefPurchases() {
        Boolean isAddFree = mSharedPreferences.getBoolean("isAddFree", false);
        if (isAddFree) {
            buyAddRemovalBtn.setText("Ad Removal Purchased");
            buyAddRemovalBtn.setEnabled(false);
        }

        Boolean isPremium = mSharedPreferences.getBoolean("isPremium", false);
        if (isPremium) {
            buyPremiumBtn.setText("Premium Purchased");
            buyPremiumBtn.setEnabled(false);
        }
    }

    private void queryPurchases() {

        //Method not being used for now, but can be used if purchases ever need to be queried in the future
        Purchase.PurchasesResult purchasesResult = mBillingClient.queryPurchases(BillingClient.SkuType.INAPP);
        if (purchasesResult != null) {
            List<Purchase> purchasesList = purchasesResult.getPurchasesList();
            System.out.println("purchasesList : " + purchasesList);
            if (purchasesList == null) {
                return;
            }
            System.out.println("List Length : " + purchasesList.size());
            if (!purchasesList.isEmpty()) {
                for (Purchase purchase : purchasesList) {
                    System.out.println("purchase.sku : "+purchase.getSku().toString());
                    handlePurchase(purchase);
                }
            }
        }

    }

    private void handlePurchase(Purchase purchase) {
        if (purchase.getSku().equals(ITEM_SKU_BARPREMIUM)) {
            mSharedPreferences.edit().putBoolean("isPremium", true).commit();
            //setAdFree(true);
            buyPremiumBtn.setText("Premium Purchased");
            buyPremiumBtn.setEnabled(false);

            AlertDialog.Builder alert_builder = new AlertDialog.Builder(this);
            alert_builder.setMessage("You have successfully purchased the premium package of our app. Please Sign Up to use the online features.").setCancelable(true)
                    .setPositiveButton("Sign Up", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            Intent loginIntent = new Intent(getApplicationContext(), SignUp.class);
                            loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            startActivity(loginIntent);
                            finish();
                        }
                    }).setNegativeButton("Home",(dialog,id)->{
                Intent intent = new Intent(getApplicationContext(),MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra("AddNewItemFlag",1);
                startActivity(intent);
            });
            AlertDialog alert = alert_builder.create();
            alert.setTitle("Congratulations !!!");
            alert.show();
        }

        if (purchase.getSku().equals(ITEM_SKU_ADREMOVAL)) {
            mSharedPreferences.edit().putBoolean("isAddFree", true).commit();
            //setAdFree(true);
            buyAddRemovalBtn.setText("Ad Removal Purchased");
            buyAddRemovalBtn.setEnabled(false);

            AlertDialog.Builder alert_builder = new AlertDialog.Builder(this);
            alert_builder.setMessage("You have successfully removed add from the app. Now enjoy the app add free.").setCancelable(true)
                    .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            intent.putExtra("AddNewItemFlag", 1);
                            startActivity(intent);
                        }
                    });
            AlertDialog alert = alert_builder.create();
            alert.setTitle("Congratulations !!!");
            alert.show();
        }
    }

    @Override
    public void onPurchasesUpdated(int responseCode, @Nullable List<Purchase> purchases) {

        //Handle the responseCode for the purchase
        //If response code is OK,  handle the purchase
        //If user already owns the item, then indicate in the shared prefs that item is owned
        //If cancelled/other code, log the error

        if (responseCode == BillingClient.BillingResponse.OK
                && purchases != null) {
            for (Purchase purchase : purchases) {
                handlePurchase(purchase);
            }
        } else if (responseCode == BillingClient.BillingResponse.USER_CANCELED) {
            // Handle an error caused by a user cancelling the purchase flow.
            //Log.d(TAG, "User Canceled" + responseCode);
        } else if (responseCode == BillingClient.BillingResponse.ITEM_ALREADY_OWNED) {
            System.out.println("Inside Already Owned if condition. btnClicked : " + btnClicked);
            if("premium".equals(btnClicked)){
                mSharedPreferences.edit().putBoolean("isPremium", true).commit();
                buyPremiumBtn.setText("Premium Purchased");
                buyPremiumBtn.setEnabled(false);

                AlertDialog.Builder alert_builder = new AlertDialog.Builder(this);
                alert_builder.setMessage("You have already purchased the premium package of our app. Please Login to resume the online features.").setCancelable(true)
                        .setPositiveButton("Login", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Intent loginIntent = new Intent(getApplicationContext(), Login.class);
                                loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                startActivity(loginIntent);
                                finish();
                            }
                        }).setNegativeButton("Home", (dialog, id) -> {
                    Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    intent.putExtra("AddNewItemFlag", 1);
                    startActivity(intent);
                });
                AlertDialog alert = alert_builder.create();
                alert.setTitle("Congratulations !!!");
                alert.show();
            }else if("addRemoval".equals(btnClicked)){
                mSharedPreferences.edit().putBoolean("isAddFree", true).commit();
                buyAddRemovalBtn.setText("Ad Removal Purchased");
                buyAddRemovalBtn.setEnabled(false);

                AlertDialog.Builder alert_builder = new AlertDialog.Builder(this);
                alert_builder.setMessage("You have already purchased add free version of app. Click Ok and enjoy the app add free.").setCancelable(true)
                        .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                intent.putExtra("AddNewItemFlag", 1);
                                startActivity(intent);
                            }
                        });
                AlertDialog alert = alert_builder.create();
                alert.setTitle("Congratulations !!!");
                alert.show();
            }
        } else {
            //Log.d(TAG, "Other code" + responseCode);
            // Handle any other error codes.
        }

    }

    @Override
    public void onBackPressed() {
        Boolean isPremium = mSharedPreferences.getBoolean("isPremium", false);
        if (isPremium) {
            Intent intent = new Intent(getApplicationContext(),MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.putExtra("AddNewItemFlag", 1);
            startActivity(intent);
        }else{
            super.onBackPressed();
        }
    }

    @Override
    public void onResume(){
        super.onResume();
    }

}
