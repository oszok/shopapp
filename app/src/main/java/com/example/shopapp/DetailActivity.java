package com.example.shopapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.shopapp.data.ProductRepository;
import com.example.shopapp.model.Product;
import com.google.android.material.appbar.MaterialToolbar;

public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCT_ID = "com.example.shopapp.PRODUCT_ID";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        long productId = getIntent().getLongExtra(EXTRA_PRODUCT_ID, -1);
        Product product = ProductRepository.getInstance().getById(productId);
        if (product == null) {
            Toast.makeText(this, R.string.product_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView textName = findViewById(R.id.text_name);
        TextView textPrice = findViewById(R.id.text_price);
        TextView textGross = findViewById(R.id.text_gross);
        TextView textAvailable = findViewById(R.id.text_available);

        textName.setText(product.getName());
        textPrice.setText(getString(R.string.price_format, product.getPrice()));
        textGross.setText(getString(R.string.gross_format, product.getGrossPrice()));
        textAvailable.setText(product.isAvailable() ? R.string.available_yes : R.string.available_no);

        findViewById(R.id.button_share).setOnClickListener(v -> {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text, product.getName(), product.getPrice()));
            startActivity(Intent.createChooser(share, getString(R.string.share_via)));
        });

        findViewById(R.id.button_call).setOnClickListener(v -> {
            Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:123456789"));
            if (dial.resolveActivity(getPackageManager()) != null) {
                startActivity(dial);
            } else {
                Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show();
            }
        });
    }
}