package com.example.sqlitedemo;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MainActivity extends AppCompatActivity implements ContactAdapter.OnContactClickListener {

    private RecyclerView recyclerView;
    private ContactAdapter adapter;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new DatabaseHelper(this);
        List<Contact> contacts = dbHelper.getAllContacts();

        adapter = new ContactAdapter(contacts);
        adapter.setOnContactClickListener(this);
        recyclerView.setAdapter(adapter);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    public void onEditClick(Contact contact, int position) {
        showEditDialog(contact, position);
    }

    @Override
    public void onDeleteClick(Contact contact, int position) {
        showDeleteDialog(contact, position);
    }

    private void showEditDialog(Contact contact, int position) {
        EditText etName = new EditText(this);
        EditText etPhone = new EditText(this);
        etName.setText(contact.getName());
        etPhone.setText(contact.getPhoneNumber());
        etName.setHint("Tên");
        etPhone.setHint("Số điện thoại");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);
        layout.addView(etName);
        layout.addView(etPhone);

        new AlertDialog.Builder(this)
                .setTitle("Sửa liên hệ")
                .setView(layout)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String newName = etName.getText().toString().trim();
                    String newPhone = etPhone.getText().toString().trim();
                    if (!newName.isEmpty() && !newPhone.isEmpty()) {
                        Contact updatedContact = new Contact(contact.getId(), newName, newPhone);
                        dbHelper.updateContact(updatedContact);
                        adapter.updateContact(position, updatedContact);
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showDeleteDialog(Contact contact, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa liên hệ")
                .setMessage("Bạn có muốn xóa liên hệ \"" + contact.getName() + "\" không?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    dbHelper.deleteContact(contact.getId());
                    adapter.removeContact(position);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
