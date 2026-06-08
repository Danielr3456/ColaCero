package com.damb.colacero;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.firebase.FirebaseApp;

public class ColaCeroApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Forzar modo claro para evitar distorsiones de color en tema oscuro
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        
        // Inicialización explícita de Firebase para evitar el error en el ViewModel
        FirebaseApp.initializeApp(this);
    }
}
