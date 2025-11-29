package com.cscorner.duolingo2.Fragment;

import android.media.MediaPlayer;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.cscorner.duolingo2.R;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

public class EntertainmentFragment extends Fragment {

    TextView tvSongName,tvStartTime,tvTotalTime;
    ImageView ivSongCoverPage,ivPrevious,ivBackword,ivPlayPause,ivForword,ivNext;
    SeekBar sbSongProgress;
    private int currentIndex = 0;
    MediaPlayer mMediaPlayer;
    private static int sTime = 0,tTime = 0,oTime = 0,bTime = 5000,fTime =5000;

    Handler handler = new Handler();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_entertainment, container, false);

        tvSongName=view.findViewById(R.id.tvEntertainmentSongName);
        tvStartTime=view.findViewById(R.id.tvEntertainmentSongCurrentTime);
        tvTotalTime=view.findViewById(R.id.tvEntertainmentSongTotalTime);

        ivSongCoverPage=view.findViewById(R.id.ivEntertainmentSongCoverPage);
        ivPrevious=view.findViewById(R.id.ivEntertainmentPrevious);
        ivBackword=view.findViewById(R.id.ivEntertainmentBackword);
        ivPlayPause=view.findViewById(R.id.ivEntertainmentPlayPause);
        ivForword=view.findViewById(R.id.ivEntertainmentForword);
        ivNext=view.findViewById(R.id.ivEntertainmentNext);
        sbSongProgress=view.findViewById(R.id.sbEntertainmentSongProgress);

        ArrayList<Integer> songArrayList = new ArrayList<>();
        songArrayList.add(0,R.raw.line_without_a_hook);
        songArrayList.add(1,R.raw.i_think_they_call_this_love);
        songArrayList.add(2,R.raw.paro);
        songArrayList.add(3,R.raw.jugrafia);
        songArrayList.add(4,R.raw.die_with_a_smile);


        mMediaPlayer=MediaPlayer.create(getActivity(),songArrayList.get(currentIndex));

        ivPlayPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mMediaPlayer !=null && mMediaPlayer.isPlaying())
                {
                    mMediaPlayer.pause();
                    ivPlayPause.setImageResource(R.drawable.icon_play);
                }
                else
                {
                    mMediaPlayer.start();
                    ivPlayPause.setImageResource(R.drawable.icon_pause);
                }

                tTime = mMediaPlayer.getDuration();
                sTime = mMediaPlayer.getCurrentPosition();
                if (oTime==0)
                {
                    sbSongProgress.setMax(tTime);
                    oTime=1;
                }

                tvTotalTime.setText(String.format("%d Min, %d Sec",
                        TimeUnit.MILLISECONDS.toMinutes(tTime),
                        TimeUnit.MILLISECONDS.toSeconds(tTime) -
                                TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(tTime))
                        ));

                tvStartTime.setText(String.format("%d Min, %d Sec",
                        TimeUnit.MILLISECONDS.toMinutes(sTime),
                        TimeUnit.MILLISECONDS.toSeconds(sTime)-
                                TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(sTime))
                        ));

                handler.postDelayed(UpdateSongProgress,1000);
                songDetails();


            }
        });

        sbSongProgress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {

                if (fromUser)
                {
                    mMediaPlayer.seekTo(progress);
                    sbSongProgress.setProgress(progress);
                }

            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        ivPrevious.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentIndex > 0)
                {
                    currentIndex--;
                }
                else
                {
                    currentIndex = songArrayList.size()-1;
                }
                if (mMediaPlayer.isPlaying())
                {
                    mMediaPlayer.stop();
                }

                if (mMediaPlayer != null)
                {
                    ivPlayPause.setImageResource(R.drawable.icon_play);
                }


                mMediaPlayer = MediaPlayer.create(getActivity(),songArrayList.get(currentIndex));
                tTime = mMediaPlayer.getDuration();
                sTime = mMediaPlayer.getCurrentPosition();
                if (oTime==0)
                {
                    sbSongProgress.setMax(tTime);
                    oTime=1;
                }

                tvTotalTime.setText(String.format("%d Min, %d Sec",
                        TimeUnit.MILLISECONDS.toMinutes(tTime),
                        TimeUnit.MILLISECONDS.toSeconds(tTime) -
                                TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(tTime))
                ));

                tvStartTime.setText(String.format("%d Min, %d Sec",
                        TimeUnit.MILLISECONDS.toMinutes(sTime),
                        TimeUnit.MILLISECONDS.toSeconds(sTime)-
                                TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(sTime))
                ));

                handler.postDelayed(UpdateSongProgress,1000);
                songDetails();

            }
        });


        ivNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentIndex < songArrayList.size() -1)
                {
                    currentIndex++;
                }
                else
                {
                    currentIndex =0;
                }

                if (mMediaPlayer.isPlaying())
                {
                    mMediaPlayer.stop();
                }

                if (mMediaPlayer != null)
                {
                    ivPlayPause.setImageResource(R.drawable.icon_play);
                }


                mMediaPlayer = MediaPlayer.create(getActivity(),songArrayList.get(currentIndex));
                tTime = mMediaPlayer.getDuration();
                sTime = mMediaPlayer.getCurrentPosition();
                if (oTime==0)
                {
                    sbSongProgress.setMax(tTime);
                    oTime=1;
                }

                tvTotalTime.setText(String.format("%d Min, %d Sec",
                        TimeUnit.MILLISECONDS.toMinutes(tTime),
                        TimeUnit.MILLISECONDS.toSeconds(tTime) -
                                TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(tTime))
                ));

                tvStartTime.setText(String.format("%d Min, %d Sec",
                        TimeUnit.MILLISECONDS.toMinutes(sTime),
                        TimeUnit.MILLISECONDS.toSeconds(sTime)-
                                TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(sTime))
                ));

                handler.postDelayed(UpdateSongProgress,1000);
                songDetails();
            }
        });

        ivBackword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if ((sTime - bTime)>0)
                {
                    sTime = sTime - bTime;
                    mMediaPlayer.seekTo(sTime);
                }
                else
                {
                    Toast.makeText(getActivity(),"cannot jump Backwor for 5 sec",Toast.LENGTH_SHORT).show();
                }

            }
        });

        ivForword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if ((sTime+fTime)<tTime)
                {
                     sTime= sTime+fTime;
                     mMediaPlayer.seekTo(sTime);
                }
                else
                {
                    Toast.makeText(getActivity(),"cannot jump for 5 sec",Toast.LENGTH_SHORT).show();
                }
            }
        });



        return view;
    }

    private void songDetails() {

        if (currentIndex == 0)
        {
            tvSongName.setText("Line Without a Hook");
            ivSongCoverPage.setImageResource(R.drawable.coverpageone);
        } else if (currentIndex == 1)
        {
            tvSongName.setText("I Think They Call This Love");
            ivSongCoverPage.setImageResource(R.drawable.they_call_this_love);

        } else if (currentIndex == 2)
        {
            tvSongName.setText("Paro");
            ivSongCoverPage.setImageResource(R.drawable.paro);
        } else if (currentIndex == 3)
        {
            tvSongName.setText("Jugrafia");
            ivSongCoverPage.setImageResource(R.drawable.jugrafia);
        } else if (currentIndex == 4)
        {
            tvSongName.setText("Die With A Smile");
            ivSongCoverPage.setImageResource(R.drawable.die_with_a_smile);
        }

    }
    private Runnable UpdateSongProgress = new Runnable() {
        @Override
        public void run() {
            sTime=mMediaPlayer.getCurrentPosition();

            tvStartTime.setText(String.format("%d Min, %d Sec",
                    TimeUnit.MILLISECONDS.toMinutes(sTime),
                    TimeUnit.MILLISECONDS.toSeconds(sTime)-
                    TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(sTime))));

            sbSongProgress.setProgress(sTime);

            handler.postDelayed(this, 1000);
        }
    };

}