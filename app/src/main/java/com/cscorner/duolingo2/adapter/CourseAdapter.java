package com.cscorner.duolingo2.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cscorner.duolingo2.AboutusActivity;
import com.cscorner.duolingo2.AboutusActivity;
import com.cscorner.duolingo2.ModelClass.CourseModel;
import com.cscorner.duolingo2.R;

import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    private Context context;
    private List<CourseModel> courseList;


    public CourseAdapter(Context context, List<CourseModel> courseList) {
        this.context = context;
        this.courseList = courseList;
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.courseitem, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        CourseModel course = courseList.get(position);


        holder.ivCourseImage.setImageResource(course.getCourseImage());
        holder.tvCourseName.setText(course.getCourseName());
        holder.tvCourseFees.setText(course.getCourseFees());


        holder.btnViewDetails.setOnClickListener(v -> {
            Intent intent = new Intent(context, AboutusActivity.class);
            intent.putExtra("courseName", course.getCourseName());
            intent.putExtra("courseFees", course.getCourseFees());
            intent.putExtra("courseImage", course.getCourseImage());
            intent.putExtra("courseDescription", course.getCourseDescription()); // if added in model
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return courseList.size();
    }


    public void updateList(List<CourseModel> newList) {
        this.courseList = newList;
        notifyDataSetChanged();
    }


    public static class CourseViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCourseImage;
        TextView tvCourseName, tvCourseFees;
        Button btnViewDetails;

        public CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCourseImage = itemView.findViewById(R.id.ivCourseImage);
            tvCourseName = itemView.findViewById(R.id.tvCourseName);
            tvCourseFees = itemView.findViewById(R.id.tvCourseFees);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
    }
}
