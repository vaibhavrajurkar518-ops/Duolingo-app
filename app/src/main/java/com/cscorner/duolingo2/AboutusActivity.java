

package com.cscorner.duolingo2;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutusActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aboutus);

        ImageView ivCourseImage = findViewById(R.id.ivCourseImage);
        TextView tvCourseName = findViewById(R.id.tvCourseName);
        TextView tvCourseFees = findViewById(R.id.tvCourseFees);
        TextView tvCourseDescription = findViewById(R.id.tvCourseDescription);


        int imageRes = getIntent().getIntExtra("courseImage", 0);
        String name = getIntent().getStringExtra("courseName");
        String fees = getIntent().getStringExtra("courseFees");
        String description = getIntent().getStringExtra("courseDescription");


        ivCourseImage.setImageResource(imageRes);
        tvCourseName.setText(name);
        tvCourseFees.setText(fees);
        tvCourseDescription.setText(description);
    }
}
