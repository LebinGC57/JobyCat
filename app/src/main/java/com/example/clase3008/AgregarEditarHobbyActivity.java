package com.example.clase3008;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AgregarEditarHobbyActivity extends AppCompatActivity {

    private EditText editTextNombre;
    private Spinner spinnerDificultad;
    private Button buttonGuardar, buttonCancelar;

    private DatabaseHelper databaseHelper;
    private boolean modoEdicion = false;
    private int hobbyId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_editar_hobby);

        // Inicializar componentes
        initComponents();

        // Configurar spinner de dificultad
        setupSpinner();

        // Verificar si es modo edición
        verificarModoEdicion();

        // Configurar listeners
        setupListeners();
    }

    private void initComponents() {
        editTextNombre = findViewById(R.id.editTextNombre);
        spinnerDificultad = findViewById(R.id.spinnerDificultad);
        buttonGuardar = findViewById(R.id.buttonGuardar);
        buttonCancelar = findViewById(R.id.buttonCancelar);

        databaseHelper = new DatabaseHelper(this);
    }

    private void setupSpinner() {
        String[] nivelesDificultad = {"Fácil", "Medio", "Difícil"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, nivelesDificultad);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDificultad.setAdapter(adapter);
    }

    private void verificarModoEdicion() {
        modoEdicion = getIntent().getBooleanExtra("modo_edicion", false);

        if (modoEdicion) {
            setTitle("Editar Hobby");
            hobbyId = getIntent().getIntExtra("hobby_id", -1);
            String nombre = getIntent().getStringExtra("hobby_nombre");
            String dificultad = getIntent().getStringExtra("hobby_dificultad");

            editTextNombre.setText(nombre);

            // Seleccionar la dificultad correcta en el spinner
            String[] niveles = {"Fácil", "Medio", "Difícil"};
            for (int i = 0; i < niveles.length; i++) {
                if (niveles[i].equals(dificultad)) {
                    spinnerDificultad.setSelection(i);
                    break;
                }
            }

            buttonGuardar.setText("Actualizar");
        } else {
            setTitle("Agregar Nuevo Hobby");
            buttonGuardar.setText("Guardar");
        }
    }

    private void setupListeners() {
        buttonGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarHobby();
            }
        });

        buttonCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void guardarHobby() {
        String nombre = editTextNombre.getText().toString().trim();
        String dificultad = spinnerDificultad.getSelectedItem().toString();

        // Validar que el nombre no esté vacío
        if (nombre.isEmpty()) {
            editTextNombre.setError("El nombre del hobby es obligatorio");
            editTextNombre.requestFocus();
            return;
        }

        // Validar que el nombre tenga al menos 3 caracteres
        if (nombre.length() < 3) {
            editTextNombre.setError("El nombre debe tener al menos 3 caracteres");
            editTextNombre.requestFocus();
            return;
        }

        // En modo agregar, verificar que no exista un hobby con el mismo nombre
        if (!modoEdicion && databaseHelper.existeHobby(nombre)) {
            editTextNombre.setError("Ya existe un hobby con este nombre");
            editTextNombre.requestFocus();
            return;
        }

        Hobby hobby = new Hobby(nombre, dificultad);

        if (modoEdicion) {
            // Actualizar hobby existente
            hobby.setId(hobbyId);
            int rowsAffected = databaseHelper.actualizarHobby(hobby);

            if (rowsAffected > 0) {
                Toast.makeText(this, "Hobby actualizado correctamente", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error al actualizar el hobby", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Agregar nuevo hobby
            long id = databaseHelper.insertarHobby(hobby);

            if (id != -1) {
                Toast.makeText(this, "Hobby guardado correctamente", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error al guardar el hobby", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
