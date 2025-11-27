package com.luzpaez.growplant.vista.adaptadores;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.luzpaez.growplant.vista.fragmentos.HacerRecordatorioFragment;
import com.luzpaez.growplant.vista.fragmentos.TareasPendientesFragment;
import com.luzpaez.growplant.vista.fragmentos.TareasCompletadasFragment;

public class RecordatorioTabsAdapter extends FragmentStateAdapter {

    public RecordatorioTabsAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new HacerRecordatorioFragment();
            case 1:
                return new TareasPendientesFragment();
            case 2:
                return new TareasCompletadasFragment();
            default:
                return new HacerRecordatorioFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
