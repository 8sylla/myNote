package com.mynotes.adapter;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.mynotes.R;
import com.mynotes.model.Note;
import java.util.List;

public class NoteAdapter extends BaseAdapter {

    private Context context;
    private List<Note> noteList;
    private LayoutInflater inflater;

    public NoteAdapter(Context context, List<Note> noteList) {
        this.context = context;
        this.noteList = noteList;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() { return noteList.size(); }

    @Override
    public Object getItem(int position) { return noteList.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_note, parent, false);
            holder = new ViewHolder();
            holder.title = convertView.findViewById(R.id.tv_title);
            holder.date = convertView.findViewById(R.id.tv_date);
            holder.desc = convertView.findViewById(R.id.tv_desc_preview);
            holder.priorityIndicator = convertView.findViewById(R.id.view_priority_color);
            holder.checkBox = convertView.findViewById(R.id.cb_done);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        final Note currentNote = noteList.get(position);

        // 1. Remplissage des textes
        holder.title.setText(currentNote.getNom());
        holder.date.setText(currentNote.getDate());
        holder.desc.setText(currentNote.getDescription());

        // 2. Gestion Couleur Priorité
        int colorRes;
        switch (currentNote.getPriority()) {
            case "Haute": colorRes = R.color.priority_high; break;
            case "Moyenne": colorRes = R.color.priority_medium; break;
            default: colorRes = R.color.priority_low; break;
        }
        holder.priorityIndicator.setBackgroundColor(ContextCompat.getColor(context, colorRes));

        // 3. GESTION SÉCURISÉE DE LA CHECKBOX (Anti-Crash)
        // a. On enlève le listener pour éviter que setChecked ne déclenche du code inutilement
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setOnClickListener(null);

        // b. On met l'état visuel
        holder.checkBox.setChecked(currentNote.isFinished());
        updateVisuals(holder, currentNote.isFinished());

        // c. On remet le listener (OnClickListener est plus sûr ici)
        holder.checkBox.setOnClickListener(v -> {
            boolean isChecked = ((CheckBox) v).isChecked();
            currentNote.setFinished(isChecked);
            updateVisuals(holder, isChecked);
        });

        return convertView;
    }

    private void updateVisuals(ViewHolder holder, boolean isDone) {
        if (isDone) {
            holder.title.setPaintFlags(holder.title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.title.setAlpha(0.5f);
        } else {
            holder.title.setPaintFlags(holder.title.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.title.setAlpha(1.0f);
        }
    }

    static class ViewHolder {
        TextView title, date, desc;
        View priorityIndicator;
        CheckBox checkBox;
    }
}