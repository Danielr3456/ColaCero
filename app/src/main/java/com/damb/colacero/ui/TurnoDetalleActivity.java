package com.damb.colacero.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.damb.colacero.R;

public class TurnoDetalleActivity extends AppCompatActivity {

    private TextView tvTicketNumero;
    private TextView tvTicketTramite;
    private TextView tvTicketSucursal;
    private TextView tvTicketEstado;
    private Button btnBack;
    private ImageButton btnBackImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_turno_detalle);

        bindViews();
        displayTurnData();

        btnBack.setOnClickListener(v -> finish());
        btnBackImage.setOnClickListener(v -> finish());
    }

    private void bindViews() {
        tvTicketNumero   = findViewById(R.id.tvTicketNumero);
        tvTicketTramite  = findViewById(R.id.tvTicketTramite);
        tvTicketSucursal = findViewById(R.id.tvTicketSucursal);
        tvTicketEstado   = findViewById(R.id.tvTicketEstado);
        btnBack          = findViewById(R.id.btnBackDetalle);
        btnBackImage     = findViewById(R.id.btnBackDetalleImage);
    }

    private void displayTurnData() {
        String ticket = getIntent().getStringExtra("NUMERO_TURNO");
        String tramite = getIntent().getStringExtra("TRAMITE");
        String sucursal = getIntent().getStringExtra("SUCURSAL");
        String estado = getIntent().getStringExtra("ESTADO");

        if (ticket != null) tvTicketNumero.setText(ticket);
        if (tramite != null) tvTicketTramite.setText(tramite);
        if (sucursal != null) tvTicketSucursal.setText(sucursal);

        if (estado != null) {
            String capitalState = estado.substring(0, 1).toUpperCase() + estado.substring(1);
            tvTicketEstado.setText(capitalState);

            if ("atendiendo".equalsIgnoreCase(estado)) {
                tvTicketEstado.setTextColor(getResources().getColor(android.R.color.holo_green_dark, getTheme()));
            } else {
                tvTicketEstado.setTextColor(getResources().getColor(R.color.colacero_blue, getTheme()));
            }
        }
    }
}
