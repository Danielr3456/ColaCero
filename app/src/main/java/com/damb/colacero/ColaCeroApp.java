package com.damb.colacero;

import android.app.Application;
import com.google.firebase.FirebaseApp;

public class ColaCeroApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Inicialización explícita de Firebase para evitar el error en el ViewModel
        FirebaseApp.initializeApp(this);
    }
}
