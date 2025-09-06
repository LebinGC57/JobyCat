package com.example.clase3008;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.content.DialogInterface;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ListView listViewHobbies;
    private FloatingActionButton fabAgregar;
    private DatabaseHelper databaseHelper;
    private HobbyAdapter adapter;
    private List<Hobby> hobbies;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Inicializar componentes
        initComponents();

        // Configurar listeners
        setupListeners();

        // Cargar hobbies
        cargarHobbies();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void initComponents() {
        listViewHobbies = findViewById(R.id.listViewHobbies);
        fabAgregar = findViewById(R.id.fabAgregar);
        databaseHelper = new DatabaseHelper(this);
    }

    private void setupListeners() {
        // Click en FAB para agregar nuevo hobby
        fabAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AgregarEditarHobbyActivity.class);
                startActivity(intent);
            }
        });

        // Click largo en item para mostrar opciones
        listViewHobbies.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                mostrarOpcionesHobby(position);
                return true;
            }
        });
    }

    private void cargarHobbies() {
        hobbies = databaseHelper.obtenerTodosLosHobbies();

        if (hobbies.isEmpty()) {
            Toast.makeText(this, "No hay hobbies registrados. ¡Agrega tu primer hobby!", Toast.LENGTH_LONG).show();
        }

        adapter = new HobbyAdapter(this, hobbies);
        listViewHobbies.setAdapter(adapter);
    }

    private void mostrarOpcionesHobby(final int position) {
        final Hobby hobby = hobbies.get(position);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Opciones para: " + hobby.getNombre())
                .setItems(new CharSequence[]{"Editar", "Eliminar"}, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which) {
                            case 0: // Editar
                                editarHobby(hobby);
                                break;
                            case 1: // Eliminar
                                confirmarEliminarHobby(hobby, position);
                                break;
                        }
                    }
                });
        builder.show();
    }

    private void editarHobby(Hobby hobby) {
        Intent intent = new Intent(MainActivity.this, AgregarEditarHobbyActivity.class);
        intent.putExtra("hobby_id", hobby.getId());
        intent.putExtra("hobby_nombre", hobby.getNombre());
        intent.putExtra("hobby_dificultad", hobby.getDificultad());
        intent.putExtra("modo_edicion", true);
        startActivity(intent);
    }

    private void confirmarEliminarHobby(final Hobby hobby, final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirmar eliminación")
                .setMessage("¿Estás seguro de que quieres eliminar el hobby '" + hobby.getNombre() + "'?")
                .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        databaseHelper.eliminarHobby(hobby.getId());
                        hobbies.remove(position);
                        adapter.notifyDataSetChanged();
                        Toast.makeText(MainActivity.this, "Hobby eliminado correctamente", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar la lista cuando regresamos de agregar/editar
        cargarHobbies();
    }
}