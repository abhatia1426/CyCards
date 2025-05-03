package com.example.androidexample.Home.Lobby;

import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

public class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {
    private final int spacing;

    public GridSpacingItemDecoration(int spacing) {
        this.spacing = spacing;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent,
                               RecyclerView.State state) {
        int position = parent.getChildAdapterPosition(view);
        int column = position % 2; // 2 columns

        outRect.left = column == 0 ? spacing : spacing / 2;
        outRect.right = column == 1 ? spacing : spacing / 2;
        outRect.top = spacing;
    }
}
