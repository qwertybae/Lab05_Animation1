package com.example.lab05_animation;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.btnEx1).setOnClickListener(v ->
                startActivity(new Intent(this, Ex1Activity.class)));

        findViewById(R.id.btnEx2).setOnClickListener(v ->
                startActivity(new Intent(this, Ex2Activity.class)));
        findViewById(R.id.btnEx3).setOnClickListener(v ->
                startActivity(new Intent(this, Ex3Activity.class)));
        findViewById(R.id.btnEx4).setOnClickListener(v ->
                startActivity(new Intent(this, Ex4Activity.class)));
        findViewById(R.id.btnEx5).setOnClickListener(v ->
                startActivity(new Intent(this, Ex5Activity.class)));
        findViewById(R.id.btnEx6).setOnClickListener(v ->
                startActivity(new Intent(this, Ex6Activity.class)));
    }
}