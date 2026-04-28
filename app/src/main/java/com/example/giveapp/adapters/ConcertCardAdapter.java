package com.example.giveapp.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.giveapp.ConcertDetailActivity;
import com.example.giveapp.R;
import com.example.giveapp.models.ConcertCard;

import java.util.ArrayList;
import java.util.List;

public class ConcertCardAdapter extends RecyclerView.Adapter<ConcertCardAdapter.ViewHolder> {

    private final List<ConcertCard> concerts = new ArrayList<>();

    public ConcertCardAdapter(List<ConcertCard> list) {
        if (list != null) {
            concerts.addAll(list);
        }
    }

    public void updateList(List<ConcertCard> list) {
        concerts.clear();

        if (list != null) {
            concerts.addAll(list);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_concert, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ConcertCard concert = concerts.get(position);
        Context context = holder.itemView.getContext();

        holder.txtArtist.setText(concert.getArtist());
        holder.txtCountry.setText(concert.getCountry());
        holder.txtProgress.setText("Meta: " + concert.getGoal());

        String image = concert.getImage();
        if (image == null) {
            image = "";
        }

        Glide.with(context)
                .load(image)
                .placeholder(R.drawable.placeholder_concert)
                .error(R.drawable.placeholder_concert)
                .into(holder.imgBackground);

        String status = concert.getStatus();

        if ("ACTIVE".equals(status)) {
            holder.txtStatus.setText("ACTIVO");
            holder.txtStatus.setTextColor(Color.parseColor("#7CFF7C"));
            holder.itemView.setAlpha(1f);

        } else if ("GOAL_REACHED".equals(status)) {
            holder.txtStatus.setText("META ALCANZADA");
            holder.txtStatus.setTextColor(Color.parseColor("#FFD54F"));
            holder.itemView.setAlpha(0.85f);

        } else {
            holder.txtStatus.setText("CERRADO");
            holder.txtStatus.setTextColor(Color.parseColor("#FF8A80"));
            holder.itemView.setAlpha(0.6f);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ConcertDetailActivity.class);
            intent.putExtra(ConcertDetailActivity.EXTRA_CONCERT_ID, concert.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return concerts.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView imgBackground;
        TextView txtArtist;
        TextView txtCountry;
        TextView txtStatus;
        TextView txtProgress;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            imgBackground = itemView.findViewById(R.id.imgBackground);
            txtArtist = itemView.findViewById(R.id.txtArtist);
            txtCountry = itemView.findViewById(R.id.txtCountry);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            txtProgress = itemView.findViewById(R.id.txtProgress);
        }
    }
}