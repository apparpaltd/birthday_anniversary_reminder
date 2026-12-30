package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.PendingPurchasesParams;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;

import java.util.Collections;
import java.util.List;

public class InAppBilling extends AppCompatActivity implements PurchasesUpdatedListener {

    private static final String TAG = "InAppBilling";

    static final String ITEM_SKU_ADREMOVAL = "bar_addremoval";
    static final String ITEM_SKU_BARPREMIUM = "bar_premium";

    private Button buyPremiumBtn, buyAddRemovalBtn, btnCancel;
    private SharedPreferences mSharedPreferences;

    private BillingClient mBillingClient;
    private String btnClicked = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_in_app_billing);

        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.LOLLIPOP) {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.BarkCyan));
            getWindow().setNavigationBarColor(ContextCompat.getColor(this, android.R.color.black));
        }
        WindowInsetsControllerCompat windowInsetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (windowInsetsController != null) {
            windowInsetsController.setAppearanceLightStatusBars(false);
        }

        mSharedPreferences = getSharedPreferences("com.apparpaltd.abhishek.birthdayanniversaryreminder", MODE_PRIVATE);

        PendingPurchasesParams pendingPurchasesParams = PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build();

        mBillingClient = BillingClient.newBuilder(InAppBilling.this)
                .setListener(this)
                .enablePendingPurchases(pendingPurchasesParams)
                .build();

        mBillingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(@NonNull BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    System.out.println("Inside start connection success");
                    queryPurchases();
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                Toast.makeText(InAppBilling.this, "Billing Fail", Toast.LENGTH_SHORT).show();
                System.out.println("Inside billing connection fail");
            }
        });

        buyPremiumBtn = (Button) findViewById(R.id.buyPremiumBtn);
        buyAddRemovalBtn = (Button) findViewById(R.id.buyAddRemovalBtn);
        btnCancel = (Button) findViewById(R.id.btnCancel);

        buyPremiumBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                btnClicked = "premium";
                launchPurchaseFlow(ITEM_SKU_BARPREMIUM);
            }
        });

        buyAddRemovalBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                btnClicked = "addRemoval";
                launchPurchaseFlow(ITEM_SKU_ADREMOVAL);
            }
        });

        btnCancel.setOnClickListener((view) -> {
            this.onBackPressed();
        });

        queryPrefPurchases();
    }

    private void launchPurchaseFlow(String productId) {
        QueryProductDetailsParams queryProductDetailsParams = QueryProductDetailsParams.newBuilder()
                .setProductList(
                        Collections.singletonList(
                                QueryProductDetailsParams.Product.newBuilder()
                                        .setProductId(productId)
                                        .setProductType(BillingClient.ProductType.INAPP)
                                        .build()
                        )
                )
                .build();

        mBillingClient.queryProductDetailsAsync(
                queryProductDetailsParams,
                (billingResult, queryProductDetailsResult) -> {
                    List<ProductDetails> productDetailsList = queryProductDetailsResult.getProductDetailsList();
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && !productDetailsList.isEmpty()) {
                        ProductDetails productDetails = productDetailsList.get(0);
                        BillingFlowParams billingFlowParams = BillingFlowParams.newBuilder()
                                .setProductDetailsParamsList(
                                        Collections.singletonList(
                                                BillingFlowParams.ProductDetailsParams.newBuilder()
                                                        .setProductDetails(productDetails)
                                                        .build()
                                        )
                                )
                                .build();
                        mBillingClient.launchBillingFlow(InAppBilling.this, billingFlowParams);
                    } else {
                        Toast.makeText(InAppBilling.this, "Unable to query product details", Toast.LENGTH_SHORT).show();
                    }
                }
        );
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
        mBillingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build(),
                (billingResult, purchases) -> {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
                        for (Purchase purchase : purchases) {
                            handlePurchase(purchase);
                        }
                    }
                }
        );
    }

    private void handlePurchase(Purchase purchase) {
        List<String> products = purchase.getProducts();
        if (products.contains(ITEM_SKU_BARPREMIUM)) {
            mSharedPreferences.edit().putBoolean("isPremium", true).commit();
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
                    }).setNegativeButton("Home", (dialog, id) -> {
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra("AddNewItemFlag", 1);
                startActivity(intent);
            });
            AlertDialog alert = alert_builder.create();
            alert.setTitle("Congratulations !!!");
            alert.show();
        }

        if (products.contains(ITEM_SKU_ADREMOVAL)) {
            mSharedPreferences.edit().putBoolean("isAddFree", true).commit();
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
    public void onPurchasesUpdated(@NonNull BillingResult billingResult, @Nullable List<Purchase> purchases) {
        int responseCode = billingResult.getResponseCode();
        if (responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (Purchase purchase : purchases) {
                handlePurchase(purchase);
            }
        } else if (responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
            // User cancelled
        } else if (responseCode == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
            if ("premium".equals(btnClicked)) {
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
            } else if ("addRemoval".equals(btnClicked)) {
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
        }
    }

    @Override
    public void onBackPressed() {
        Boolean isPremium = mSharedPreferences.getBoolean("isPremium", false);
        if (isPremium) {
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.putExtra("AddNewItemFlag", 1);
            startActivity(intent);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }
}
