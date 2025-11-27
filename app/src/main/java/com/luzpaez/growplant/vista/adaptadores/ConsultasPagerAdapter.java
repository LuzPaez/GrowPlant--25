package com.luzpaez.growplant.vista.adaptadores;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.luzpaez.growplant.vista.fragmentos.CapituloFragment;

import java.util.List;

public class ConsultasPagerAdapter extends FragmentStateAdapter {

    private final List<String> archivosHtml;

    public ConsultasPagerAdapter(@NonNull FragmentActivity fragmentActivity, List<String> archivosHtml) {
        super(fragmentActivity);
        this.archivosHtml = archivosHtml;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return CapituloFragment.newInstance("file:///android_asset/recursos/" + archivosHtml.get(position));
    }

    @Override
    public int getItemCount() {
        return archivosHtml.size();
    }
}
