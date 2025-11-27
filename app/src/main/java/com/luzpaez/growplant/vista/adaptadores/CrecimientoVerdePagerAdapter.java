package com.luzpaez.growplant.vista.adaptadores;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.luzpaez.growplant.vista.fragmentos.EstadisticasFragment;
import com.luzpaez.growplant.vista.fragmentos.ProgresosFragment;

public class CrecimientoVerdePagerAdapter extends FragmentStateAdapter {

    public CrecimientoVerdePagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return position == 0 ? new EstadisticasFragment() : new ProgresosFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
