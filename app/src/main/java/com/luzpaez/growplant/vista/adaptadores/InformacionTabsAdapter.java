package com.luzpaez.growplant.vista.adaptadores;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.luzpaez.growplant.vista.fragmentos.InfoIAFragment;
import com.luzpaez.growplant.vista.fragmentos.InfoGeneralFragment;
import com.luzpaez.growplant.vista.fragmentos.InfoGuardadoFragment;

public class InformacionTabsAdapter extends FragmentStateAdapter {

    public InformacionTabsAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new InfoIAFragment();
            case 1:
                return new InfoGeneralFragment();
            case 2:
                return new InfoGuardadoFragment();
            default:
                return new InfoGeneralFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}


