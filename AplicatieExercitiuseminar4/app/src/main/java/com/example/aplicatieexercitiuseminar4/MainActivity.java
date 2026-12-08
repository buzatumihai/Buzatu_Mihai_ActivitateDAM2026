package com.example.aplicatieexercitiuseminar4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private TextView tvRezultat;
    private Button btnAdaugaBmw;
    private Button btnAfiseazaLista;
    private Button btnImagini;
    private EditText etCautaNume;
    private Button btnCauta;
    private Button btnNumarTotal;

    private ArrayList<BMW> listaBmw = new ArrayList<>();

    private final ActivityResultLauncher<Intent> addBmwLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle bundle = result.getData().getExtras();
                    if (bundle != null) {
                        BMW bmwPrimit = (BMW) bundle.getSerializable("BMW_OBJECT");
                        if (bmwPrimit != null) {
                            listaBmw.add(bmwPrimit);
                            tvRezultat.setText(bmwPrimit.toString());
                            Toast.makeText(MainActivity.this,
                                    "Obiect adăugat în listă!\nTotal obiecte: " + listaBmw.size(),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                }
            }
    );

    private final ActivityResultLauncher<Intent> listBmwLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    //noinspection unchecked
                    ArrayList<BMW> updatedList = (ArrayList<BMW>) result.getData().getSerializableExtra("LISTA_BMW");
                    if (updatedList != null) {
                        listaBmw = updatedList;
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvRezultat = findViewById(R.id.tvRezultat);
        btnAdaugaBmw = findViewById(R.id.btnAdaugaBmw);
        btnAfiseazaLista = findViewById(R.id.btnAfiseazaLista);
        btnImagini = findViewById(R.id.btnImagini);
        etCautaNume = findViewById(R.id.etCautaNume);
        btnCauta = findViewById(R.id.btnCauta);
        btnNumarTotal = findViewById(R.id.btnNumarTotal);

        btnAdaugaBmw.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddBmwActivity.class);
            addBmwLauncher.launch(intent);
        });

        btnAfiseazaLista.setOnClickListener(v -> {
            if (listaBmw.isEmpty()) {
                Toast.makeText(MainActivity.this,
                        "Lista este goală! Adăugați mai întâi un obiect BMW.",
                        Toast.LENGTH_SHORT).show();
            }
            Intent intent = new Intent(MainActivity.this, ListBmwActivity.class);
            intent.putExtra("LISTA_BMW", listaBmw);
            listBmwLauncher.launch(intent);
        });

        // Deschidere activitate de afișare imagini
        btnImagini.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ImaginiActivity.class);
            startActivity(intent);
        });

        // Căutare în baza de date a unui BMW după nume (selecție pe baza unui criteriu)
        btnCauta.setOnClickListener(v -> {
            String numeCautat = etCautaNume.getText().toString().trim();
            if (numeCautat.isEmpty()) {
                Toast.makeText(MainActivity.this,
                        "Introduceți un nume de căutat!", Toast.LENGTH_SHORT).show();
                return;
            }

            BmwDao bmwDao = BmwDatabase.getInstance(getApplicationContext()).bmwDao();
            new Thread(() -> {
                // Selecția se face pe un thread separat (Room nu permite pe thread-ul principal)
                BMW bmwGasit = bmwDao.getByNume(numeCautat);

                // Afișarea rezultatului se face pe thread-ul principal
                runOnUiThread(() -> {
                    if (bmwGasit != null) {
                        tvRezultat.setText(bmwGasit.toString());
                    } else {
                        tvRezultat.setText("Nu există niciun BMW cu numele: " + numeCautat);
                    }
                });
            }).start();
        });

        // Afișarea numărului total de BMW-uri salvate în baza de date
        btnNumarTotal.setOnClickListener(v -> {
            BmwDao bmwDao = BmwDatabase.getInstance(getApplicationContext()).bmwDao();
            new Thread(() -> {
                int numar = bmwDao.count();
                runOnUiThread(() ->
                        tvRezultat.setText("Număr total de BMW-uri în baza de date: " + numar));
            }).start();
        });
    }
}
