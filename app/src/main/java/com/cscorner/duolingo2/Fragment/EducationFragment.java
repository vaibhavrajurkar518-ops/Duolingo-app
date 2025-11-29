package com.cscorner.duolingo2.Fragment;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.cscorner.duolingo2.R;
import com.denzcoskun.imageslider.ImageSlider;
import com.denzcoskun.imageslider.constants.AnimationTypes;
import com.denzcoskun.imageslider.constants.ScaleTypes;
import com.denzcoskun.imageslider.models.SlideModel;

import java.util.ArrayList;

public class EducationFragment extends Fragment {

    private ImageSlider imageSlider;
    private GridLayout gridLayout;

    // Sample course data
    private final String[] courseName = {
            "Learn Japanese", "Learn Hindi", "Learn English", "Learn Sanskrit"
    };

    private final String[] coursePrice = {
            "5000 rs/", "2000 rs/", "2000 rs", "40000 rs"
    };

    private final String[] courseOffer = {
            "20% Off", "10% Off", "30% Off", "10% Off"
    };

    private final String[] courseDetails = {
            "Learn how to Speak and Write",
            "Learn The Purest form of Hindi",
            "Learn how to Speak and Write",
            "Learn Sanskrit"
    };

    private final int[] courseImage = {
            R.drawable.image4,
            R.drawable.hindi,
            R.drawable.english,
            R.drawable.sanskrit
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_education, container, false);

        // --- Image Slider Setup ---
        imageSlider = view.findViewById(R.id.isEducationImageSlider);
        ArrayList<SlideModel> slideModelArrayList = new ArrayList<>();
        slideModelArrayList.add(new SlideModel(R.drawable.coverpageone, "Line Without A Hook", ScaleTypes.CENTER_CROP));
        slideModelArrayList.add(new SlideModel(
                "https://blog.duolingo.com/content/images/2024/05/cover_ds-growth-model.png",
                "Want to Master In Languages?", ScaleTypes.CENTER_CROP));
        slideModelArrayList.add(new SlideModel(
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRbBd8ClXaAKh1hUITf9im86_cD81jNF_6VoA&s",
                "Learn with music", ScaleTypes.CENTER_CROP));
        imageSlider.setImageList(slideModelArrayList);
        imageSlider.setSlideAnimation(AnimationTypes.CUBE_IN);

        // Toast for debug
        Toast.makeText(getActivity(), "Education Fragment Loaded", Toast.LENGTH_SHORT).show();

        // --- Grid Layout Setup ---
        gridLayout = view.findViewById(R.id.glEducationcourses);
        LayoutInflater itemInflater = LayoutInflater.from(getActivity());

        for (int i = 0; i < courseName.length; i++) {
            View itemView = itemInflater.inflate(R.layout.custum_list_course, gridLayout, false);

            // Bind views
            ImageView ivCourseImage = itemView.findViewById(R.id.ivCustemCourseImage);
            TextView tvCourseOffer = itemView.findViewById(R.id.tvCustomListCourseOffer);
            TextView tvCourseName = itemView.findViewById(R.id.tvCustomListCourseCourseName);
            TextView tvCourseDetails = itemView.findViewById(R.id.tvCustomListCourseCourseDetails);
            TextView tvCoursePrice = itemView.findViewById(R.id.tvCustomListCourseCoursePrice);

            // Set data
            ivCourseImage.setImageResource(courseImage[i]);
            tvCourseName.setText(courseName[i]);
            tvCourseDetails.setText(courseDetails[i]);
            tvCoursePrice.setText(coursePrice[i]);
            tvCourseOffer.setText(courseOffer[i]);

            // Equal width columns
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(8, 8, 8, 8);
            itemView.setLayoutParams(params);

            // Click listener for course items
            final int index = i;
            itemView.setOnClickListener(v -> {
                Toast.makeText(getActivity(), "Clicked: " + courseName[index], Toast.LENGTH_SHORT).show();
            });

            // Add view to GridLayout
            gridLayout.addView(itemView);
        }

        return view;
    }
}
