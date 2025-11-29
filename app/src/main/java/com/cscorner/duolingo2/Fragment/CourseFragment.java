
package com.cscorner.duolingo2.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cscorner.duolingo2.ModelClass.CourseModel;
import com.cscorner.duolingo2.R;
import com.cscorner.duolingo2.adapter.CourseAdapter;

import java.util.ArrayList;
import java.util.List;

public class CourseFragment extends Fragment {

    private RecyclerView recyclerCourses;
    private SearchView searchViewCourses;
    private CourseAdapter courseAdapter;
    private List<CourseModel> courseList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_courses, container, false);

        recyclerCourses = view.findViewById(R.id.recyclerCourses);
        searchViewCourses = view.findViewById(R.id.searchViewCourses);

        recyclerCourses.setLayoutManager(new LinearLayoutManager(getContext()));

        loadCourses();


        courseAdapter = new CourseAdapter(getContext(), courseList);
        recyclerCourses.setAdapter(courseAdapter);

        searchViewCourses.clearFocus();
        searchViewCourses.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterCourses(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterCourses(newText);
                return true;
            }
        });

        return view;
    }

    private void loadCourses() {
        courseList = new ArrayList<>();
        courseList.add(new CourseModel(
                1,
                R.drawable.image4,
                "Japanese",
                "$100",
                "Learn Japanese from basics to advanced, including writing, speaking, and cultural nuances."
        ));
        courseList.add(new CourseModel(
                2,
                R.drawable.hindi,
                "Hindi",
                "$120",
                "Master Hindi speaking, reading, and writing with interactive lessons and real-life examples."
        ));
        courseList.add(new CourseModel(
                3,
                R.drawable.english,
                "English",
                "$150",
                "Improve your English fluency, vocabulary, and grammar with practical exercises."
        ));
        courseList.add(new CourseModel(
                4,
                R.drawable.sanskrit,
                "Sanskrit",
                "$200",
                "Understand the ancient language of Sanskrit with guided pronunciation and script learning."
        ));
    }

    private void filterCourses(String text) {
        List<CourseModel> filteredList = new ArrayList<>();
        for (CourseModel course : courseList) {
            if (course.getCourseName().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(course);
            }
        }
        courseAdapter.updateList(filteredList);
    }
}
