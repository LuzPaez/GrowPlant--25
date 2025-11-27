package com.luzpaez.growplant.vista.adaptadores;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.luzpaez.growplant.vista.fragmentos.CuentaFragment;
import com.luzpaez.growplant.vista.fragmentos.ObjetivoFragment;
import com.luzpaez.growplant.vista.fragmentos.PerfilFragment;

public class ConfigTabsAdapter extends FragmentStateAdapter {

    public ConfigTabsAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new PerfilFragment();
            case 1:
                return new ObjetivoFragment();
            case 2:
                return new CuentaFragment();
            default:
                return new PerfilFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
