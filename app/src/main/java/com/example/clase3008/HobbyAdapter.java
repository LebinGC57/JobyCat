package com.example.clase3008;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import java.util.List;

public class HobbyAdapter extends ArrayAdapter<Hobby> {

    private Context context;
    private List<Hobby> hobbies;

    public HobbyAdapter(Context context, List<Hobby> hobbies) {
        super(context, R.layout.item_hobby, hobbies);
        this.context = context;
        this.hobbies = hobbies;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(context);
            convertView = inflater.inflate(R.layout.item_hobby, parent, false);
        }

        Hobby hobby = hobbies.get(position);

        TextView textNombre = convertView.findViewById(R.id.textNombreHobby);
        TextView textDificultad = convertView.findViewById(R.id.textDificultadHobby);

        textNombre.setText(hobby.getNombre());
        textDificultad.setText(hobby.getDificultad());

        // Cambiar color según dificultad
        switch (hobby.getDificultad()) {
            case "Fácil":
                textDificultad.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
                break;
            case "Medio":
                textDificultad.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
                break;
            case "Difícil":
                textDificultad.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
                break;
        }

        return convertView;
    }
}
