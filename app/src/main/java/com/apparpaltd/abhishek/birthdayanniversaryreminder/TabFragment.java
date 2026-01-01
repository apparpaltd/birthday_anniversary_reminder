package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.support.annotation.Nullable;
import android.support.design.widget.TabLayout;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentStatePagerAdapter;
import android.support.v4.view.ViewPager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

/**
 * Created by Abhishek on 5/27/2016.
 */
public class TabFragment extends Fragment {


    public static TabLayout tabLayout;
    public static ViewPager viewPager;
    public static int int_items = 3;
    public static int currentItem = 1;
    ViewAllEventsFragment viewAllEventsFragment;
    UpcomingEventsFragment upcomingEventsFragment;

    public TabFragment(){
        currentItem=1;
    }

    public TabFragment(int AddNewItemFlag){
        currentItem=AddNewItemFlag;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        /**
         *Inflate tab_layout and setup Views.
         */
        //System.out.println("Inside onCreate in TabFragment");
        //System.out.println("savedInstanceState : "+savedInstanceState);
        View x =  inflater.inflate(R.layout.tab_layout,null);
        tabLayout = (TabLayout) x.findViewById(R.id.tabs);
        viewPager = (ViewPager) x.findViewById(R.id.viewpager);
        viewAllEventsFragment = new ViewAllEventsFragment();
        upcomingEventsFragment = new UpcomingEventsFragment();
        return x;

    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        //System.out.println("Inside onViewCreated in TabFragment");
        //System.out.println("savedInstanceState in onViewCreated : " + savedInstanceState);

        /**
         *Set an Adapter for the View Pager
         */

        if(savedInstanceState != null){
            currentItem = savedInstanceState.getInt("currentItem");
            //System.out.println("savedInstanceState not null and currentItem = "+currentItem);
            viewPager.setCurrentItem(currentItem);
        }
        else {
            final MyAdapter adapter = new MyAdapter(getChildFragmentManager());
            viewPager.setAdapter(adapter);
            viewPager.setCurrentItem(currentItem);
            //System.out.println("viewPager : " + viewPager + " adapter : " + adapter + " Current Item = " + viewPager.getCurrentItem());
        }

        //need to add in BR
        try{
            if(currentItem ==0){
                ((MainActivity) getActivity()).mSearchMenuItem.setVisible(false);
            }
        }catch (Exception e){

        }

        //changes for updating other tabs on adding new event
        viewPager.setOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                if (position == 0) {
                    //adapter.notifyDataSetChanged();
                    currentItem = 0;
                    ((MainActivity) getActivity()).mSearchMenuItem.setVisible(false);
                }
                if (position == 1) {
                    //adapter.notifyDataSetChanged();
                    currentItem = 1;
                    ((MainActivity) getActivity()).mSearchMenuItem.setVisible(true);
                }
                if (position == 2) {
                    //adapter.notifyDataSetChanged();
                    currentItem = 2;
                    ((MainActivity)getActivity()).mSearchMenuItem.setVisible(true);
                    viewAllEventsFragment.filter(((MainActivity) getActivity()).searchEditText.getText().toString());
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
        /**
         * Now , this is a workaround ,
         * The setupWithViewPager dose't works without the runnable .
         * Maybe a Support Library Bug .
         */

        tabLayout.post(new Runnable() {
            @Override
            public void run() {
                tabLayout.setupWithViewPager(viewPager);
            }
        });
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        outState.putInt("currentItem", currentItem);
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        //System.out.println("Inside onActivityResult in Tabfragment | " + viewPager.getCurrentItem());
        //AddNewItemFragment frag = (AddNewItemFragment)getChildFragmentManager().getFragments().get(1);
        //frag.onActivityResult(requestCode, resultCode, data);
        for (Fragment fragment : getChildFragmentManager().getFragments()) {
            if(fragment instanceof AddNewItemFragment) {
                fragment.onActivityResult(requestCode, resultCode, data);
            }
        }
        /*for(int i=0; i<3; i++){
            getChildFragmentManager().getFragments().get(i).onActivityResult(requestCode, resultCode, data);
            super.onActivityResult(requestCode, resultCode, data);
        }*/
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        //System.out.println("In TabFragment onRequestPermissionsResult");
        for (Fragment fragment : getChildFragmentManager().getFragments()) {
            if(fragment instanceof AddNewItemFragment) {
                fragment.onRequestPermissionsResult(requestCode, permissions, grantResults);
            }
        }
    }

    class MyAdapter extends FragmentStatePagerAdapter {

        public MyAdapter(FragmentManager fm) {

            super(fm);
        }

        /**
         * Return fragment with respect to Position .
         */

        @Override
        public Fragment getItem(int position)
        {
            //System.out.println("Position = "+position);
            switch (position){
                case 0 : return new AddNewItemFragment();
                case 1 : return upcomingEventsFragment;
                case 2 : return viewAllEventsFragment;
            }
            return null;
        }

        @Override
        public int getCount() {

            return int_items;

        }

        /**
         * This method returns the title of the tab according to the position.
         */

        @Override
        public CharSequence getPageTitle(int position) {

            switch (position){
                case 0 :
                    return "Add";
                case 1 :
                    return "Upcoming";
                case 2 :
                    return "All";
            }
            return null;
        }

        @Override
        public int getItemPosition(Object object) {
            return POSITION_NONE;
        }

        @Override
        public void restoreState(Parcelable arg0, ClassLoader arg1) {
            //do nothing here! no call to super.restoreState(arg0, arg1);
        }
    }

}