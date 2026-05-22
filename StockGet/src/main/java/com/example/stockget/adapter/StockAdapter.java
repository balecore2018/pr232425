package com.example.stockget.adapter;

import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stockget.model.StockItem;
import com.example.stockget.view.StockCardView;

import java.util.ArrayList;
import java.util.List;

public class StockAdapter extends RecyclerView.Adapter<StockAdapter.StockViewHolder> {

    public interface OnStockClickListener {
        void onStockClick(StockItem item, int position);
    }

    private List<StockItem> items = new ArrayList<>();
    private OnStockClickListener clickListener;

    public StockAdapter() {}

    public StockAdapter(OnStockClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnStockClickListener(OnStockClickListener listener) {
        this.clickListener = listener;
    }

    public void setItems(List<StockItem> newItems) {
        DiffUtil.DiffResult diff = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override public int getOldListSize() { return items.size(); }
            @Override public int getNewListSize() { return newItems.size(); }

            @Override
            public boolean areItemsTheSame(int oldPos, int newPos) {
                // Сравниваем по id (публичное поле int)
                return items.get(oldPos).id == newItems.get(newPos).id;
            }

            @Override
            public boolean areContentsTheSame(int oldPos, int newPos) {
                StockItem o = items.get(oldPos);
                StockItem n = newItems.get(newPos);
                // Сравниваем название и цену акции
                return o.getName().equals(n.getName()) && o.salePrice == n.salePrice;
            }
        });

        items = new ArrayList<>(newItems);
        diff.dispatchUpdatesTo(this);
    }

    @NonNull
    @Override
    public StockViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        StockCardView card = new StockCardView(parent.getContext());
        card.setLayoutParams(new RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        return new StockViewHolder(card);
    }

    @Override
    public void onBindViewHolder(@NonNull StockViewHolder holder, int position) {
        StockItem item = items.get(position);
        holder.cardView.bind(item);
        holder.cardView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onStockClick(item, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class StockViewHolder extends RecyclerView.ViewHolder {
        final StockCardView cardView;
        StockViewHolder(@NonNull StockCardView card) {
            super(card);
            this.cardView = card;
        }
    }
}
