package com.example.notesapp.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.example.notesapp.R;
import com.example.notesapp.room.Note;

import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.ViewHolder> {

    List<Note> list;
    OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEdit(Note note);
        void onDelete(Note note);
    }

    public NoteAdapter(List<Note> list, OnItemClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView title, desc, tvTime;
        ImageView edit, delete;
        MaterialCardView cardNote; // 🎨 ADD THIS

        public ViewHolder(View itemView) {
            super(itemView);

            title = itemView.findViewById(R.id.tvTitle);
            desc = itemView.findViewById(R.id.tvDesc);
            tvTime = itemView.findViewById(R.id.tvTime);
            edit = itemView.findViewById(R.id.ivEdit);
            delete = itemView.findViewById(R.id.ivDelete);

            cardNote = itemView.findViewById(R.id.cardNote); // 🎨 IMPORTANT
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Note note = list.get(position);

        holder.title.setText(note.getTitle());
        holder.desc.setText(note.getDescription());

        // ✅ SAFE TIME
        holder.tvTime.setText(
                note.getTime() != null ? note.getTime() : "No time"
        );

        // 🎨 APPLY COLOR (SAFE)
        try {
            holder.cardNote.setCardBackgroundColor(
                    Color.parseColor(note.getColor())
            );
        } catch (Exception e) {
            holder.cardNote.setCardBackgroundColor(
                    Color.parseColor("#FFFFFF") // default
            );
        }

        // ✏️ Edit
        holder.edit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(note);
            }
        });

        // ❌ Delete
        holder.delete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(note);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    public void updateList(List<Note> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }
}