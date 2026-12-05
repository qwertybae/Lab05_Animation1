package com.example.lab05_animation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.view.View;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.RecyclerView;

public class CustomItemAnimator extends DefaultItemAnimator {

    public CustomItemAnimator() {
        setAddDuration(350);
        setRemoveDuration(350);
        setMoveDuration(300);
    }

    @Override
    public boolean animateAdd(RecyclerView.ViewHolder holder) {
        dispatchAddStarting(holder);
        View view = holder.itemView;
        view.setAlpha(0f);
        view.setTranslationX(view.getRootView().getWidth() * 0.4f);

        view.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(getAddDuration())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        view.animate().setListener(null);
                        dispatchAddFinished(holder);
                    }
                })
                .start();
        return true;
    }

    @Override
    public boolean animateRemove(RecyclerView.ViewHolder holder) {
        dispatchRemoveStarting(holder);
        View view = holder.itemView;

        view.animate()
                .alpha(0f)
                .translationX(-view.getWidth() * 0.5f)
                .setDuration(getRemoveDuration())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        view.animate().setListener(null);
                        view.setAlpha(1f);
                        view.setTranslationX(0f);
                        dispatchRemoveFinished(holder);
                    }
                })
                .start();
        return true;
    }
}