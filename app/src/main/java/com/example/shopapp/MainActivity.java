package com.example.shopapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.shopapp.data.ProductRepository;
import com.example.shopapp.model.Product;
import com.example.shopapp.ui.ProductAdapter;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity implements ProductAdapter.OnProductClickListener {

    private ProductRepository repository;
    private ProductAdapter adapter;

    private final ActivityResultLauncher<Intent> addProductLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    String category = data.getStringExtra(AddProductActivity.EXTRA_CATEGORY);
                    if (category == null) {
                        category = "Inne";
                    }
                    Product product = repository.add(
                            data.getStringExtra(AddProductActivity.EXTRA_NAME),
                            data.getDoubleExtra(AddProductActivity.EXTRA_PRICE, 0),
                            category,
                            true);
                    adapter.addProduct(product);
                    Snackbar.make(findViewById(R.id.main), getString(R.string.added, product.getName()), Snackbar.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        repository = ProductRepository.getInstance();
        adapter = new ProductAdapter(this);

        RecyclerView recycler = findViewById(R.id.recycler_products);
        recycler.setAdapter(adapter);
        adapter.setProducts(repository.getAll());
    }

    @Override
    public void onProductClick(Product product) {
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_PRODUCT_ID, product.getId());
        startActivity(intent);
    }

    @Override
    public void onProductLongClick(Product product) {
        confirmDelete(product);
    }

    private void confirmDelete(Product product) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, product.getName()))
                .setPositiveButton(R.string.delete_confirm, (dialog, which) -> {
                    repository.remove(product.getId());
                    adapter.removeProduct(product);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_add) {
            addProductLauncher.launch(new Intent(this, AddProductActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            Toast.makeText(this, R.string.about_text, Toast.LENGTH_LONG).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}