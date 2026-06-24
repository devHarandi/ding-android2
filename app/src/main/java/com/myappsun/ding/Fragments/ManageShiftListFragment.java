package com.myappsun.ding.Fragments;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.EmployeeManageActivity;
import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.DayOfWeekModel;
import com.myappsun.ding.Model.ShiftModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.SaveLocalData;
import com.myappsun.ding.View.AdapterListener;
import com.myappsun.ding.View.ManageShiftAdapter;
import com.myappsun.ding.View.MyGridLayoutManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import me.toptas.fancyshowcase.FancyShowCaseView;
import me.toptas.fancyshowcase.OnViewInflateListener;

/**
 * Created by APPSUN101 on 2017-02-21.
 */

public class ManageShiftListFragment extends Fragment {
    private RecyclerView employeeList;
    private CatLoadingView mView;
    private TextView emptyText;
    private FancyShowCaseView fancyShowCaseView1, fancyShowCaseView0;
    private View myView;
    private ImageButton refreshBtn;
    private Activity myActivity;
    private Context mContext;
    private List<ShiftModel> dataList;
    private boolean refreshState = false;

    //private boolean isPause = false;
    public static final ManageShiftListFragment newInstance() {
        ManageShiftListFragment f = new ManageShiftListFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.manage_shift_list_fragment, container, false);
        mView = new CatLoadingView();
        AppHelper.changeFont(v);
        Log.d("ContextStatus","ManageShiftListFragment");
        emptyText = (TextView) v.findViewById(R.id.empty_list);
        emptyText.setText(getActivity().getResources().getString(R.string.empty_shift_msg));

        myActivity = getActivity();
        mContext = DingApplication.getInstance().getContext();

        employeeList = (RecyclerView) v.findViewById(R.id.shift_list);
        getData();


        final FloatingActionButton fab = (FloatingActionButton) v.findViewById(R.id.shift_fab);

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /*ManagerControler.daysOfWeekList = new ArrayList<>();
                ManagerControler.internalData = new ArrayList<>();
                ManagerControler.officialRxceptionData = new ArrayList<>();
                ManagerControler.globalOfficialList = new ArrayList<>();

                ManagerControler.shiftTitle = "";*/
                ManagerControler.isEdit = false;
                ManagerControler.isDraft = false;
                ManagerControler.editShiftId = 0;
                ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_ADD_SHIFT_FRAGMENT, "");
            }
        });
        employeeList.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                if (dy > 0)
                    fab.hide();
                else if (dy <= 0)
                    fab.show();
            }
        });
        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        TextView toolbarTitle = (TextView) toolbar.findViewById(R.id.toolbar_title);
        toolbarTitle.setText(getActivity().getResources().getString(R.string.shift_title) +
                System.getProperty("line.separator") + DingApplication.getInstance().getNodTitle());
        refreshBtn = (ImageButton) toolbar.findViewById(R.id.refresh_btn);
        refreshBtn.setVisibility(View.VISIBLE);
        refreshBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!refreshState) {
                    refreshState = true;
                    getData();
                }

            }
        });

        myView = v;
        return v;
    }

    private void showGuid() {
        if (isAdded()) {
            try {
                if (AppHelper.isViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST)) {

                    fancyShowCaseView0 = new FancyShowCaseView.Builder(myActivity)
                            .focusOn(refreshBtn)
                            .focusCircleRadiusFactor(1.5)
                            .fitSystemWindows(true)
                            .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                                @Override
                                public void onViewInflated(View view) {
                                    ((TextView) view.findViewById(R.id.guid_desc)).setText(mContext.getResources().getString(R.string.refresh_shift_list_guid));
                                    ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                                    view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            fancyShowCaseView0.removeView();
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_DRAWER);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_INSERT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_MANAGER);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REPORT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST);
                                        }
                                    });
                                    ((Button) view.findViewById(R.id.btn_action_1)).setTypeface(DingApplication.getInstance().getCustomFont());
                                }
                            })
                            .closeOnTouch(false)
                            .build();
                    fancyShowCaseView1 = new FancyShowCaseView.Builder(myActivity)
                            .focusOn(myView.findViewById(R.id.shift_fab))
                            .focusCircleRadiusFactor(1.5)
                            .fitSystemWindows(true)
                            .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                                @Override
                                public void onViewInflated(View view) {
                                    ((TextView) view.findViewById(R.id.guid_desc)).setText(mContext.getResources().getString(R.string.shift_add_guid));
                                    ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                                    view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            fancyShowCaseView1.removeView();
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_DRAWER);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_INSERT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_MANAGER);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST_MISSION);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REPORT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_EMPLOYEE_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST);
                                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_REQUEST);
                                        }
                                    });
                                    ((Button) view.findViewById(R.id.btn_action_1)).setTypeface(DingApplication.getInstance().getCustomFont());
                                    RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                    params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                                    params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                                    view.findViewById(R.id.btn_action_1).setLayoutParams(params);
                                }
                            })
                            .closeOnTouch(false)
                            .build();


                    fancyShowCaseView0.show();
                    if (fancyShowCaseView1 != null) {
                        fancyShowCaseView1.show();
                    }
                    fancyShowCaseView0.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (fancyShowCaseView0 != null && fancyShowCaseView0.isShown()) {
                                fancyShowCaseView0.removeView();
                            }
                            if (fancyShowCaseView1 != null) {
                                fancyShowCaseView1.show();
                            }
                        }
                    });
                    fancyShowCaseView1.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (fancyShowCaseView1 != null && fancyShowCaseView1.isShown()) {
                                fancyShowCaseView1.removeView();
                            }
                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT_LIST);
                        }
                    });

                }
            } catch (Exception ex) {

            }
        }

    }


    private void getData() {
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();

            Fragment frag = getActivity().getSupportFragmentManager().findFragmentByTag("MVIEW_SHOW");
            if (frag != null) {
                getActivity().getSupportFragmentManager().beginTransaction().remove(frag).commit();
            }

            if (!mView.isVisible() && !mView.isAdded()) {
                mView.show(getActivity().getSupportFragmentManager(), "MVIEW_SHOW");
            } else {
                mView.dismiss();
                if (!mView.isAdded())
                    mView.show(getActivity().getSupportFragmentManager(), "MVIEW_SHOW");
            }

            ManagerControler.getShiftList(token, nodid, new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {

                    try {
                        mView.dismiss();
                        refreshState = false;
                        if (!error) {
                            try {
                                JSONArray employeeArray = new JSONObject(message).getJSONArray("items");
                                if (employeeArray.length() > 0) {
                                    emptyText.setVisibility(View.GONE);
                                    showList(employeeArray);
                                } else {
                                    emptyText.setText(getActivity().getResources().getString(R.string.empty_shift_msg));
                                    emptyText.setVisibility(View.VISIBLE);
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                                emptyText.setText(getActivity().getResources().getString(R.string.check_net_msg));
                                emptyText.setVisibility(View.VISIBLE);
                            }
                        } else {
                            if (message.contains("toserror")) {
                                Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                mainIntent.putExtra("toserror", "true");
                                startActivity(mainIntent);
                            } else if (message.contains("logout")) {
                                AppHelper.clearData();
                                Intent intent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                intent.putExtra("EXIT", true);
                                startActivity(intent);
                            } else if (message.contains("resetnodes")) {
                                Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(mainIntent);
                            } else {
                                emptyText.setText(getActivity().getResources().getString(R.string.check_net_msg));
                                emptyText.setVisibility(View.VISIBLE);
                                Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                            }

                        }
                    } catch (Exception ex) {

                    }
                    showGuid();

                }
            });
        }
    }

    private void showList(JSONArray array) throws JSONException {
        if (isAdded()) {
            dataList = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                ShiftModel model = (new GsonHelper<ShiftModel>()).ConvertStringToModel(array.getJSONObject(i).toString(),
                        ShiftModel.class);
                dataList.add(model);
            }

            SaveLocalData local = new SaveLocalData(getActivity().getApplicationContext());
            if (local.getBooleanValue(PrefKeyName.HAS_DRAFT_SHIFT.toString())) {
                String name = local.getStringValue(PrefKeyName.DRAFT_SHIFT_NAME.toString());
                dataList.add(new ShiftModel(-2, getActivity().getResources().getString(R.string.draft_shift_title_not) + "(" + name + ")", false));
            }

            ManageShiftAdapter adapter = new ManageShiftAdapter(dataList, getActivity().getApplicationContext(), new AdapterListener() {
                @Override
                public void getAction(int pos, long id, int action) {
                    SaveLocalData local = new SaveLocalData(getActivity().getApplicationContext());
                    if (action == Constants.RECYCLER_EDIT_ACTION) {
                        if (local.getBooleanValue(PrefKeyName.HAS_DRAFT_SHIFT.toString())) {
                            if (dataList.get(pos).getId() == -2) {
                                ManagerControler.getSavesData();
                                ManagerControler.editShiftId = -2;
                                ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_ADD_SHIFT_FRAGMENT, "");

                                return;
                            }
                        }
                        String token = DingApplication.getInstance().getToken();
                        int nodid = DingApplication.getInstance().getNodId();
                        long editShiftId = dataList.get(pos).getId();
                        if (!mView.isAdded())
                            mView.show(getActivity().getSupportFragmentManager(), "");
                        ManagerControler.getEditShift(token, nodid, editShiftId, new GetRegisterControlerListener() {
                            @Override
                            public void onRegisterResultListener(boolean error, String message) {
                                try {
                                    mView.dismiss();
                                    if (!error) {
                                        ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_ADD_SHIFT_FRAGMENT, "");
                                    } else {
                                        if (message.contains("toserror")) {
                                            Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                            mainIntent.putExtra("toserror", "true");
                                            startActivity(mainIntent);
                                        } else if (message.contains("logout")) {
                                            AppHelper.clearData();
                                            Intent intent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                            intent.putExtra("EXIT", true);
                                            startActivity(intent);
                                        } else if (message.contains("resetnodes")) {
                                            Intent mainIntent = new Intent(getActivity().getApplicationContext(), SplashActivity.class);
                                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                            startActivity(mainIntent);
                                        } else {
                                            Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                } catch (Exception ex) {

                                }

                            }
                        });
                    } else {
                        if (local.getBooleanValue(PrefKeyName.HAS_DRAFT_SHIFT.toString())) {
                            if (dataList.get(pos).getId() == -2) {
                                showMessageDialog(-2);
                            } else {
                                long removetShiftId = dataList.get(pos).getId();
                                showMessageDialog(removetShiftId);
                            }
                        } else {
                            long removetShiftId = dataList.get(pos).getId();
                            showMessageDialog(removetShiftId);
                        }

                    }
                }
            });
            employeeList.setAdapter(adapter);

            MyGridLayoutManager llm = new MyGridLayoutManager(getActivity().getApplicationContext());
            llm.setOrientation(LinearLayoutManager.VERTICAL);
            employeeList.setLayoutManager(llm);
        }
    }

    private void removeDraft() {
        SaveLocalData local = new SaveLocalData(getActivity().getApplicationContext());
        local.setBooleanValue(PrefKeyName.HAS_DRAFT_SHIFT.toString(), false);
        local.setStringValue(PrefKeyName.DRAFT_SHIFT.toString(), "");
        ManagerControler.daysOfWeekList = new ArrayList<>();
        ManagerControler.internalData = new ArrayList<>();
        ManagerControler.officialRxceptionData = new ArrayList<>();
        ManagerControler.internalEditList = new ArrayList<>();
        ManagerControler.globalOfficialList = new ArrayList<>();
        ManagerControler.hasHoliday = true;
        ManagerControler.hasHolidayOverLoad = false;
        ManagerControler.shiftTitle = "";
        for (int i = 0; i < 7; i++) {
            ManagerControler.daysOfWeekList.add(new DayOfWeekModel());
        }
        getData();
    }

    private void removeShift(long shiftid) {
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();
            if (!mView.isAdded())
                mView.show(getActivity().getSupportFragmentManager(), "MVIEW_SHOW");
            ManagerControler.removeShift(token, nodid, shiftid, new GetRegisterControlerListener() {
                @Override
                public void onRegisterResultListener(boolean error, String message) {
                    try {
                        mView.dismiss();
                        if (!error) {
                            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.success_remove_shift_msg), Toast.LENGTH_SHORT).show();
                            getData();
                        } else {
                            Toast.makeText(getActivity().getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                }
            });
        }
    }

    private void showMessageDialog(final long id) {
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.remove_dialog);

            AppCompatButton okBtn = (AppCompatButton) dialog.findViewById(R.id.ok_btn);
            okBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (id == -2) {
                        removeDraft();
                    } else {
                        removeShift(id);
                    }
                    dialog.dismiss();
                }
            });
            AppCompatButton cancelBtn = (AppCompatButton) dialog.findViewById(R.id.cancel_btn);
            cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    return;

                }
            });
            ViewGroup view = (ViewGroup) dialog.getWindow().getDecorView();
            AppHelper.changeFont(view);

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(dialog.getWindow().getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            dialog.show();
            dialog.getWindow().setAttributes(lp);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK) {

                    if (getActivity() == null) {
                        if (DingApplication.getInstance().isManager()) {
                            Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), ManagerActivity.class);
                            DingApplication.getInstance().getContext().startActivity(managerIntent);
                        } else {
                            Intent managerIntent = new Intent(DingApplication.getInstance().getContext(), EmployeeManageActivity.class);
                            DingApplication.getInstance().getContext().startActivity(managerIntent);
                        }
                    } else {
                        ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_LIST_FRAGMENT, "");
                    }
                    return true;
                }
                return false;
            }
        });
        /*if (isPause){
            if (dataList == null || dataList.size() ==0){
                getData();
            }
            isPause = false;
        }*/

    }

    @Override
    public void onPause() {
        if (fancyShowCaseView0 != null && fancyShowCaseView0.isShown()) {
            fancyShowCaseView0.removeView();
        }
        if (fancyShowCaseView1 != null && fancyShowCaseView1.isShown()) {
            fancyShowCaseView1.removeView();
        }

        if (mView != null && mView.isVisible()) {
            mView.dismiss();
        }
        //isPause = true;
        super.onPause();
    }
}
