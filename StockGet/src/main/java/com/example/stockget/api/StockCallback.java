package com.example.stockget.api;

import com.example.stockget.model.StockItem;
import java.util.List;

public interface StockCallback {
    void onSuccess(List<StockItem> items);
    void onError(String errorMessage);
}
