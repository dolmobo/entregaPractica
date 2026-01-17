package com.dedigo.pmdm06_juego;

import android.animation.Animator;
import android.animation.AnimatorInflater;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;

public class GameActivity extends Activity {

    Toast toast;
    ImageButton imb00, imb01, imb02, imb10, imb11, imb12,
            imb20, imb21, imb22, imb30, imb31, imb32;
    ImageButton[] tablero = new ImageButton[12];
    TextView txtRecord, txtIntentos, txtAciertos;

    int record, intentos, aciertos;

    int[] imagenes;
    int[] sonidos;
    int fondo;
    ArrayList<Integer> arrayDesordenado;
    ImageButton primero;
    int numeroPrimero, numeroSegundo;
    boolean bloqueo = false;
    final Handler temporizador = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        Bundle datos = getIntent().getExtras();
        if (datos != null) {
            record = datos.getInt("record");
        }
        iniciar();
    }

    private void iniciar() {
        cargarTablero();
        cargarTextos();
        cargarImagenes();
        cargarSonidos();

        arrayDesordenado = barajar(imagenes.length);

        for (int i = 0; i < tablero.length; i++) {
            tablero[i].setScaleType(ImageView.ScaleType.CENTER_CROP);
            tablero[i].setImageResource(fondo);
            tablero[i].setEnabled(true);


            final int finall = i;
            tablero[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (!bloqueo) {
                        comprobarSeleccion(finall, tablero[finall]);
                    }
                }
            });
        }
    }

    private void cargarTablero() {
        tablero[0] = findViewById(R.id.imb00);
        tablero[1] = findViewById(R.id.imb01);
        tablero[2] = findViewById(R.id.imb02);
        tablero[3] = findViewById(R.id.imb10);
        tablero[4] = findViewById(R.id.imb11);
        tablero[5] = findViewById(R.id.imb12);
        tablero[6] = findViewById(R.id.imb20);
        tablero[7] = findViewById(R.id.imb21);
        tablero[8] = findViewById(R.id.imb22);
        tablero[9] = findViewById(R.id.imb30);
        tablero[10] = findViewById(R.id.imb31);
        tablero[11] = findViewById(R.id.imb32);
    }

    private void cargarTextos() {
        intentos = 0;
        aciertos = 0;
        txtRecord = findViewById(R.id.txtRecord);
        txtIntentos = findViewById(R.id.txtIntentos);
        txtAciertos = findViewById(R.id.txtAciertos);

        txtRecord.setText("" + record);
        txtIntentos.setText("" + intentos);
        txtAciertos.setText("" + aciertos);
    }

    private void cargarImagenes() {
        imagenes = new int[]{
                R.drawable.caballo,
                R.drawable.gato,
                R.drawable.cerdo,
                R.drawable.pato,
                R.drawable.perro,
                R.drawable.vaca
        };
        fondo = R.drawable.cara;
    }

    private void cargarSonidos() {
        sonidos = new int[]{
                R.raw.caballo,
                R.raw.gato,
                R.raw.cerdo,
                R.raw.pato,
                R.raw.perro,
                R.raw.vaca
        };
    }

    private ArrayList<Integer> barajar(int longitud) {
        ArrayList<Integer> result = new ArrayList<>();

        for (int i = 0; i < longitud * 2; i++) {
            result.add(i % longitud);
        }
        Collections.shuffle(result);
        return result;
    }

    private void comprobarSeleccion(int i, final ImageButton imb) {

        if (arrayDesordenado.get(i) < sonidos.length) {
            MediaPlayer.create(this, sonidos[arrayDesordenado.get(i)]).start();
        }

        @SuppressLint("ResourceType")
        Animator animator = AnimatorInflater.loadAnimator(this, R.anim.rotar_y);
        animator.setTarget(imb);
        animator.start();

        if (primero == null) {
            primero = imb;
            primero.setScaleType(ImageView.ScaleType.CENTER_CROP);
            primero.setImageResource(imagenes[arrayDesordenado.get(i)]);
            primero.setEnabled(false);
            numeroPrimero = arrayDesordenado.get(i);
        } else {

            bloqueo = true;
            ImageButton segundo = imb;
            segundo.setScaleType(ImageView.ScaleType.CENTER_CROP);
            segundo.setImageResource(imagenes[arrayDesordenado.get(i)]);
            segundo.setEnabled(false);
            numeroSegundo = arrayDesordenado.get(i);

            intentos++;
            txtIntentos.setText("" + intentos);

            if (numeroPrimero == numeroSegundo) {
                primero = null;
                bloqueo = false;
                aciertos++;
                txtAciertos.setText("" + aciertos);

                if (aciertos == imagenes.length) {
                    toast = Toast.makeText(getApplicationContext(), "¡Enhorabuena! \n Has ganado.", Toast.LENGTH_LONG);
                    toast.show();

                    temporizador.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Intent data = new Intent();
                            if (intentos < record || record == 0) {
                                data.putExtra("record", intentos);
                                setResult(RESULT_OK, data);
                                Toast.makeText(getApplicationContext(), "¡¡¡Nuevo récord!!!", Toast.LENGTH_LONG).show();
                            } else {
                                data.putExtra("record", record);
                                setResult(RESULT_OK, data);
                            }
                            finish();
                        }
                    }, 2000);
                }

            } else {
                final ImageButton segundoFinal = segundo;
                temporizador.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        primero.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        primero.setImageResource(fondo);
                        primero.setEnabled(true);

                        segundoFinal.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        segundoFinal.setImageResource(fondo);
                        segundoFinal.setEnabled(true);

                        primero = null;
                        bloqueo = false;
                    }
                }, 500);
            }
        }
    }
}