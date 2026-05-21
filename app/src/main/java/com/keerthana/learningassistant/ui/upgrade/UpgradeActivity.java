package com.keerthana.learningassistant.ui.upgrade;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.keerthana.learningassistant.R;

public class UpgradeActivity extends AppCompatActivity {

    private TextView btnBack;
    private Button btnBuyStarter, btnBuyIntermediate, btnBuyAdvanced;
    private String currentPlan = "Free";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upgrade);

        // Load current plan
        SharedPreferences prefs = getSharedPreferences("LearningApp", MODE_PRIVATE);
        currentPlan = prefs.getString("plan", "Free");

        btnBack = findViewById(R.id.btnBack);
        btnBuyStarter = findViewById(R.id.btnBuyStarter);
        btnBuyIntermediate = findViewById(R.id.btnBuyIntermediate);
        btnBuyAdvanced = findViewById(R.id.btnBuyAdvanced);

        // Update button labels if already on a plan
        updatePlanButtons();

        btnBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });

        btnBuyStarter.setOnClickListener(v ->
                showPaymentSheet("Starter", "$4.99/month"));

        btnBuyIntermediate.setOnClickListener(v ->
                showPaymentSheet("Intermediate", "$9.99/month"));

        btnBuyAdvanced.setOnClickListener(v ->
                showPaymentSheet("Advanced", "$14.99/month"));
    }

    private void showPaymentSheet(String planName, String price) {
        // Create bottom sheet dialog
        BottomSheetDialog bottomSheet = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this)
                .inflate(R.layout.fragment_payment_bottom_sheet, null);

        TextView tvPaymentPlan = sheetView.findViewById(R.id.tvPaymentPlan);
        Button btnConfirm = sheetView.findViewById(R.id.btnConfirmPayment);
        Button btnCancel = sheetView.findViewById(R.id.btnCancelPayment);

        tvPaymentPlan.setText(planName + " Plan — " + price);

        btnConfirm.setOnClickListener(v -> {
            // Simulate successful payment
            bottomSheet.dismiss();
            handlePaymentSuccess(planName);
        });

        btnCancel.setOnClickListener(v -> bottomSheet.dismiss());

        bottomSheet.setContentView(sheetView);
        bottomSheet.show();
    }

    private void handlePaymentSuccess(String planName) {
        // Save plan to SharedPreferences
        SharedPreferences prefs = getSharedPreferences("LearningApp", MODE_PRIVATE);
        prefs.edit().putString("plan", planName).apply();
        currentPlan = planName;

        // Update buttons
        updatePlanButtons();

        Toast.makeText(this,
                "🎉 Successfully upgraded to " + planName + " plan!",
                Toast.LENGTH_LONG).show();
    }

    private void updatePlanButtons() {
        // Reset all buttons
        btnBuyStarter.setText("Purchase");
        btnBuyIntermediate.setText("Purchase");
        btnBuyAdvanced.setText("Purchase");

        // Show current plan
        switch (currentPlan) {
            case "Starter":
                btnBuyStarter.setText("✓ Current Plan");
                btnBuyStarter.setEnabled(false);
                break;
            case "Intermediate":
                btnBuyIntermediate.setText("✓ Current Plan");
                btnBuyIntermediate.setEnabled(false);
                break;
            case "Advanced":
                btnBuyAdvanced.setText("✓ Current Plan");
                btnBuyAdvanced.setEnabled(false);
                break;
        }
    }
}