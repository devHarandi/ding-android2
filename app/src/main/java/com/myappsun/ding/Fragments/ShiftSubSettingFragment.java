package com.myappsun.ding.Fragments;

import android.app.Dialog;
import android.content.res.Resources;
import android.graphics.Paint;
import android.os.Bundle;
import android.os.Handler;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Model.DayOfWeekModel;
import com.myappsun.ding.Model.SubShiftModel;
import com.myappsun.ding.R;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.ItemClickSupport;
import com.myappsun.ding.View.MyGridLayoutManager;
import com.myappsun.ding.View.OfficialHoliddayListener;
import com.myappsun.ding.View.SubShiftListAdapter;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import me.toptas.fancyshowcase.FancyShowCaseView;
import me.toptas.fancyshowcase.FocusShape;
import me.toptas.fancyshowcase.OnViewInflateListener;

/**
 * Created by APPSUN101 on 2017-02-22.
 */

public class ShiftSubSettingFragment extends Fragment {
    private List<SubShiftModel> data = new ArrayList<>();
    private DayOfWeekModel thisModel = new DayOfWeekModel();
    private RecyclerView subShiftList;
    private AppCompatButton startBtn, endBtn, delayTimeBtn, expandTimeBtn;
    private TextView timeWidthTxt;
    private boolean isEdit = false;
    private int editPos = -1;
    private int dayNum = 0;
    private AppCompatCheckBox isEzafeCheck;
    private AppCompatButton forjeTimeBtn;

    private static final int CURRECT_TIME = 0, TIME_ERROR_START_NOTFILL = 1, TIME_ERROR_END_NOTFILL = 2, START_GREATER_THAN_END = 3,
            TIME_ERROR_STARTEND_NOTFILL = 5;
    private TimePicker picker;
    private AppCompatCheckBox holidayCheck, afterWorkCheck, beginOverloadCheck, delayJobranCheck;
    private FancyShowCaseView fancyShowCaseView1, fancyShowCaseView0, fancyShowCaseView2, fancyShowCaseView3, fancyShowCaseView4, fancyShowCaseView5;

    private View myView;
    private boolean isAdvance = false;
    private Dialog subDialog;
    private Dialog ydialog, datadialog, mdialog, hdialog;
    boolean hasBeginOverLoad = false;
    boolean hasDelayJobran = false;

    public static final ShiftSubSettingFragment newInstance(int dayNum) {
        ShiftSubSettingFragment f = new ShiftSubSettingFragment();
        Bundle bdl = new Bundle();
        bdl.putInt("day", dayNum);
        f.setArguments(bdl);
        return f;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dayNum = Integer.parseInt(getArguments().get("day").toString());

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.shift_subsetting_fragment, container, false);


        final RelativeLayout addSubBtn = (RelativeLayout) v.findViewById(R.id.add_subshift_layout);
        addSubBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSubSettingDialog(null);
            }
        });
        thisModel.setDay(dayNum);
        AppHelper.changeFont(v);
        subShiftList = (RecyclerView) v.findViewById(R.id.subshift_list);
        setRecycler();
        final AppCompatButton likeYesterDayCheck = (AppCompatButton) v.findViewById(R.id.sameas_check);
        holidayCheck = (AppCompatCheckBox) v.findViewById(R.id.holiday_check);
        if (holidayCheck.isChecked()) {
            addSubBtn.setEnabled(false);
            thisModel.setIs_holiday(true);
            likeYesterDayCheck.setVisibility(View.INVISIBLE);
        } else {
            addSubBtn.setEnabled(true);
            thisModel.setIs_holiday(false);
            likeYesterDayCheck.setVisibility(View.VISIBLE);
        }
        holidayCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    if (!holidayCheck.isShown()) {
                        addSubBtn.setEnabled(false);
                        thisModel.setIs_holiday(true);
                        likeYesterDayCheck.setVisibility(View.INVISIBLE);
                        data = new ArrayList<>();
                        setRecycler();
                        thisModel.setSub_shifts(new ArrayList<SubShiftModel>());
                    } else {
                        if (data != null && data.size() > 0) {
                            showMessageHolidayDialog(addSubBtn, likeYesterDayCheck);
                        } else {
                            addSubBtn.setEnabled(false);
                            thisModel.setIs_holiday(true);
                            likeYesterDayCheck.setVisibility(View.INVISIBLE);
                            data = new ArrayList<>();
                            setRecycler();
                            thisModel.setSub_shifts(new ArrayList<SubShiftModel>());
                        }

                    }

                } else {
                    addSubBtn.setEnabled(true);
                    thisModel.setIs_holiday(false);
                    if (dayNum == 0) {
                        likeYesterDayCheck.setVisibility(View.INVISIBLE);
                    } else {
                        likeYesterDayCheck.setVisibility(View.VISIBLE);
                    }
                }
            }
        });

        if (ManagerControler.isEdit || ManagerControler.isDraft) {
            for (int k = 0; k < ManagerControler.daysOfWeekList.size(); k++) {
                if (ManagerControler.daysOfWeekList.get(k).getDay() == dayNum) {
                    thisModel = ManagerControler.daysOfWeekList.get(dayNum);
                }
            }
            holidayCheck.setChecked(thisModel.is_holiday());
            if (!thisModel.is_holiday()) {
                data = thisModel.getSub_shifts();
            }
            setRecycler();
        }
        if (dayNum == 0) {
            likeYesterDayCheck.setVisibility(View.INVISIBLE);
        }
        likeYesterDayCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMessageDialog();
            }
        });
        myView = v;

        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                showGuid();
            }
        }, 1000);
        return v;
    }

    private void showGuid() {
        if (isAdded()) {
            try {
                if (AppHelper.isViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT)) {
                    fancyShowCaseView0 = new FancyShowCaseView.Builder(getActivity())
                            .focusOn(getActivity().findViewById(R.id.shiftname_edttxt))
                            .focusShape(FocusShape.ROUNDED_RECTANGLE)
                            .roundRectRadius(50)
                            .fitSystemWindows(true)
                            .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                                @Override
                                public void onViewInflated(View view) {
                                    ((TextView) view.findViewById(R.id.guid_desc)).setText(getActivity().getResources().getString(R.string.shiftinfo_shift_title_guid));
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
                    fancyShowCaseView1 = new FancyShowCaseView.Builder(getActivity())
                            .focusOn(getActivity().findViewById(R.id.days_tablayout))
                            .focusShape(FocusShape.ROUNDED_RECTANGLE)
                            .roundRectRadius(50)
                            .fitSystemWindows(true)
                            .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                                @Override
                                public void onViewInflated(View view) {
                                    ((TextView) view.findViewById(R.id.guid_desc)).setText(getActivity().getResources().getString(R.string.shiftinfo_choose_day_guid));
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

                                }
                            })
                            .closeOnTouch(false)
                            .build();
                    fancyShowCaseView2 = new FancyShowCaseView.Builder(getActivity())
                            .focusOn(myView.findViewById(R.id.subsetting_layout))
                            .focusShape(FocusShape.ROUNDED_RECTANGLE)
                            .roundRectRadius(50)
                            .fitSystemWindows(true)
                            .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                                @Override
                                public void onViewInflated(View view) {
                                    ((TextView) view.findViewById(R.id.guid_desc)).setText(getActivity().getResources().getString(R.string.shiftinfo_day_setting_guid));
                                    ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());
                                    RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                    params.addRule(RelativeLayout.ALIGN_PARENT_TOP);
                                    params.setMargins(0, 50, 0, 0);
                                    view.findViewById(R.id.guid_desc).setLayoutParams(params);
                                    view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            fancyShowCaseView2.removeView();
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
                    fancyShowCaseView3 = new FancyShowCaseView.Builder(getActivity())
                            .focusOn(getActivity().findViewById(R.id.subshift_list))
                            .focusShape(FocusShape.ROUNDED_RECTANGLE)
                            .roundRectRadius(50)
                            .fitSystemWindows(true)
                            .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                                @Override
                                public void onViewInflated(View view) {
                                    ((TextView) view.findViewById(R.id.guid_desc)).setText(getActivity().getResources().getString(R.string.shiftinfo_sub_shift_guid));
                                    ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());
                                    RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                    params.addRule(RelativeLayout.ALIGN_PARENT_TOP);
                                    params.setMargins(0, 50, 0, 0);
                                    view.findViewById(R.id.guid_desc).setLayoutParams(params);
                                    view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            fancyShowCaseView3.removeView();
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
                    fancyShowCaseView4 = new FancyShowCaseView.Builder(getActivity())
                            .focusOn(getActivity().findViewById(R.id.ok_btn))
                            .focusCircleRadiusFactor(1.5)
                            .fitSystemWindows(true)
                            .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                                @Override
                                public void onViewInflated(View view) {
                                    ((TextView) view.findViewById(R.id.guid_desc)).setText(getActivity().getResources().getString(R.string.shiftinfo_save_btn_guid));
                                    ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                                    view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            fancyShowCaseView4.removeView();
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
                    fancyShowCaseView5 = new FancyShowCaseView.Builder(getActivity())
                            .focusOn(getActivity().findViewById(R.id.correct_btn))
                            .focusCircleRadiusFactor(1.5)
                            .fitSystemWindows(true)
                            .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                                @Override
                                public void onViewInflated(View view) {
                                    ((TextView) view.findViewById(R.id.guid_desc)).setText(getActivity().getResources().getString(R.string.shiftinfo_empty_btn_guid));
                                    ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());

                                    view.findViewById(R.id.btn_action_1).setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            fancyShowCaseView5.removeView();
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

                    if (fancyShowCaseView0 != null) {
                        fancyShowCaseView0.show();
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
                            if (fancyShowCaseView2 != null) {
                                fancyShowCaseView2.show();
                            }


                        }
                    });
                    fancyShowCaseView2.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (fancyShowCaseView2 != null && fancyShowCaseView2.isShown()) {
                                fancyShowCaseView2.removeView();
                            }
                            if (fancyShowCaseView3 != null) {
                                fancyShowCaseView3.show();
                            }


                        }
                    });
                    fancyShowCaseView3.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (fancyShowCaseView3 != null && fancyShowCaseView3.isShown()) {
                                fancyShowCaseView3.removeView();
                            }
                            if (fancyShowCaseView4 != null) {
                                fancyShowCaseView4.show();
                            }


                        }
                    });
                    fancyShowCaseView4.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (fancyShowCaseView4 != null && fancyShowCaseView4.isShown()) {
                                fancyShowCaseView4.removeView();
                            }
                            if (fancyShowCaseView5 != null) {
                                fancyShowCaseView5.show();
                            }


                        }
                    });
                    fancyShowCaseView5.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (fancyShowCaseView5 != null && fancyShowCaseView5.isShown()) {
                                fancyShowCaseView5.removeView();
                            }

                            AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_SHIFT);
                        }
                    });

                }
            } catch (Exception ex) {

            }
        }
    }

    private void doDuchYesterDay() {
        int pos = dayNum - 1;
        DayOfWeekModel dayModel = ManagerControler.daysOfWeekList.get(pos);
        if (dayModel.is_holiday()) {
            holidayCheck.setChecked(true);
            thisModel.setIs_holiday(true);
            thisModel.setSub_shifts(new ArrayList<SubShiftModel>());
        } else {
            holidayCheck.setChecked(false);
            thisModel.setIs_holiday(false);
            if (dayModel.getSub_shifts() != null && dayModel.getSub_shifts().size() > 0) {
                data = dayModel.getSub_shifts();
                setRecycler();
            } else {
                Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.lastday_withoutshift_start), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showMessageDialog() {
        if (isAdded()) {
            ydialog = new Dialog(getActivity());
            ydialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            ydialog.setContentView(R.layout.exit_dialog);

            AppCompatButton okBtn = (AppCompatButton) ydialog.findViewById(R.id.ok_btn);
            okBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    doDuchYesterDay();
                    ydialog.dismiss();
                }
            });
            AppCompatButton cancelBtn = (AppCompatButton) ydialog.findViewById(R.id.cancel_btn);
            cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ydialog.dismiss();
                    return;

                }
            });

            TextView messageTxt = (TextView) ydialog.findViewById(R.id.message_txt);
            messageTxt.setText(getActivity().getResources().getString(R.string.shift_such_lastday_msg));
            ViewGroup view = (ViewGroup) ydialog.getWindow().getDecorView();
            AppHelper.changeFont(view);

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(ydialog.getWindow().getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            ydialog.show();
            ydialog.getWindow().setAttributes(lp);
        }
    }

    private void showMessageHolidayDialog(final RelativeLayout addSubBtn, final AppCompatButton likeYesterDayCheck) {
        if (isAdded()) {
            hdialog = new Dialog(getActivity());
            hdialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            hdialog.setContentView(R.layout.exit_dialog);
            hdialog.setCancelable(false);
            AppCompatButton okBtn = (AppCompatButton) hdialog.findViewById(R.id.ok_btn);
            okBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    addSubBtn.setEnabled(false);
                    thisModel.setIs_holiday(true);
                    likeYesterDayCheck.setVisibility(View.INVISIBLE);
                    data = new ArrayList<>();
                    setRecycler();
                    thisModel.setSub_shifts(new ArrayList<SubShiftModel>());
                    hdialog.dismiss();
                }
            });
            AppCompatButton cancelBtn = (AppCompatButton) hdialog.findViewById(R.id.cancel_btn);
            cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    holidayCheck.setChecked(false);
                    hdialog.dismiss();
                    return;

                }
            });

            TextView messageTxt = (TextView) hdialog.findViewById(R.id.message_txt);
            messageTxt.setText(getActivity().getResources().getString(R.string.shiftdayform_set_holiday_alert_body));
            ViewGroup view = (ViewGroup) hdialog.getWindow().getDecorView();
            AppHelper.changeFont(view);

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(hdialog.getWindow().getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            hdialog.show();
            hdialog.getWindow().setAttributes(lp);
        }
    }

    public int getNumber() {
        return dayNum;
    }

    public DayOfWeekModel getDayOfWeekData() {
        thisModel.setSub_shifts(data);
        return thisModel;
    }

    private void setRecycler() {
        if (data != null && data.size() > 0) {
            SubShiftListAdapter adapter = new SubShiftListAdapter(data, getActivity().getApplicationContext(), new OfficialHoliddayListener() {
                @Override
                public void getItemChangeChecked(int pos, boolean isChecked) {
                    showMessageDialog(pos);
                   /* data.remove(pos);
                    thisModel.setSub_shifts(data);
                    setRecycler();*/
                }
            });
            subShiftList.setAdapter(adapter);
            MyGridLayoutManager llm = new MyGridLayoutManager(getActivity().getApplicationContext());
            llm.setOrientation(LinearLayoutManager.VERTICAL);
            subShiftList.setLayoutManager(llm);
            ItemClickSupport.addTo(subShiftList).setOnItemClickListener(new ItemClickSupport.OnItemClickListener() {
                @Override
                public void onItemClicked(RecyclerView recyclerView, int position, View v) {

                    if (position >= 0) {
                        isEdit = true;
                        editPos = position;
                        showSubSettingDialog(data.get(position));
                    }
                }
            });
        } else {
            if (data == null) {
                subShiftList.setAdapter(null);
            } else {
                SubShiftListAdapter adapter = new SubShiftListAdapter(data, getActivity().getApplicationContext(), new OfficialHoliddayListener() {
                    @Override
                    public void getItemChangeChecked(int pos, boolean isChecked) {
                        showMessageDialog(pos);
                    }
                });
                subShiftList.setAdapter(adapter);
                MyGridLayoutManager llm = new MyGridLayoutManager(getActivity().getApplicationContext());
                llm.setOrientation(LinearLayoutManager.VERTICAL);
                subShiftList.setLayoutManager(llm);
            }
        }
    }

    private void showMessageDialog(final int pos) {
        if (isAdded()) {
            mdialog = new Dialog(getActivity());
            mdialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            mdialog.setContentView(R.layout.exit_dialog);

            TextView txtMessage = (TextView) mdialog.findViewById(R.id.message_txt);
            txtMessage.setText(getActivity().getResources().getString(R.string.remove_confirm_msg));
            AppCompatButton okBtn = (AppCompatButton) mdialog.findViewById(R.id.ok_btn);
            okBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (pos < data.size()) {
                        data.remove(pos);
                        thisModel.setSub_shifts(data);
                        setRecycler();
                        mdialog.dismiss();
                    }
                }
            });
            AppCompatButton cancelBtn = (AppCompatButton) mdialog.findViewById(R.id.cancel_btn);
            cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mdialog.dismiss();
                    return;

                }
            });
            ViewGroup view = (ViewGroup) mdialog.getWindow().getDecorView();
            AppHelper.changeFont(view);

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(mdialog.getWindow().getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            mdialog.show();
            mdialog.getWindow().setAttributes(lp);
        }
    }

    private void showSubSettingDialog(SubShiftModel editModel) {
        if (isAdded()) {
            subDialog = new Dialog(getActivity(),R.style.AppTheme);
            subDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            subDialog.setContentView(R.layout.subshift_item_expand);

            ViewGroup view = (ViewGroup) subDialog.getWindow().getDecorView();
            AppHelper.changeFont(view);

            beginOverloadCheck = subDialog.findViewById(R.id.begin_overload_check);
            delayJobranCheck = subDialog.findViewById(R.id.delay_time_replace_check);
            ImageView closeDialog = (ImageView) subDialog.findViewById(R.id.clos_btn);
            closeDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    isEdit = false;
                    isAdvance = false;
                    subDialog.dismiss();
                }
            });
            final ScrollView scrollView = (ScrollView) subDialog.findViewById(R.id.expand_layout);
            if (isEdit) {
                isAdvance = false;
                try {
                    isAdvance = editModel.is_advances();
                    beginOverloadCheck.setChecked(editModel.isHas_start_overtime());
                    delayJobranCheck.setChecked(editModel.isCoverable_delay());
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                if (isAdvance)
                    scrollView.setVisibility(View.VISIBLE);
                else
                    scrollView.setVisibility(View.GONE);
            }


            RelativeLayout advanceTitle = (RelativeLayout) subDialog.findViewById(R.id.add_subshift_layout);

            advanceTitle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (isAdvance) {
                        isAdvance = false;
                        scrollView.setVisibility(View.GONE);
                    } else {
                        isAdvance = true;
                        scrollView.setVisibility(View.VISIBLE);
                    }
                }
            });
            startBtn = (AppCompatButton) subDialog.findViewById(R.id.start_time_btn);
            startBtn.setText("08:00");
            final LinearLayout startLayput = (LinearLayout) subDialog.findViewById(R.id.start_time_layout);
            startBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showDatePicker(startLayput, true, false);
                }
            });

            endBtn = (AppCompatButton) subDialog.findViewById(R.id.end_time_btn);
            endBtn.setText("17:00");
            final LinearLayout endLayput = (LinearLayout) subDialog.findViewById(R.id.end_time_layout);
            endBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showDatePicker(endLayput, false, true);
                }
            });

            delayTimeBtn = (AppCompatButton) subDialog.findViewById(R.id.delay_time_btn);
            delayTimeBtn.setText("08:00");
            final LinearLayout delayLayput = (LinearLayout) subDialog.findViewById(R.id.delay_time_layout);
            delayTimeBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showDatePicker(delayLayput, false, false);
                }
            });

            expandTimeBtn = (AppCompatButton) subDialog.findViewById(R.id.expand_time_btn);
            final LinearLayout expandLayput = (LinearLayout) subDialog.findViewById(R.id.expand_time_layout);
            expandTimeBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showDatePicker(expandLayput, false, false);
                }
            });

            forjeTimeBtn = (AppCompatButton) subDialog.findViewById(R.id.exit_forje_time_btn);

            final LinearLayout forjrLayput = (LinearLayout) subDialog.findViewById(R.id.exit_forje_time_layout);
            forjeTimeBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showDatePicker(forjrLayput, false, false);
                }
            });
            afterWorkCheck = (AppCompatCheckBox) subDialog.findViewById(R.id.calexpand_check);
            expandLayput.setVisibility(View.GONE);
            forjrLayput.setVisibility(View.GONE);
            afterWorkCheck.setVisibility(View.GONE);


            isEzafeCheck = (AppCompatCheckBox) subDialog.findViewById(R.id.hasexpand_check);
            isEzafeCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (isChecked) {
                        expandLayput.setVisibility(View.VISIBLE);
                        forjrLayput.setVisibility(View.VISIBLE);
                        afterWorkCheck.setVisibility(View.VISIBLE);
                        beginOverloadCheck.setVisibility(View.VISIBLE);
                        delayJobranCheck.setVisibility(View.VISIBLE);


                        forjrLayput.getChildAt(0).setVisibility(View.VISIBLE);
                        forjeTimeBtn.setText("23:59");
                        if (endBtn.getText().toString().isEmpty()) {
                            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_end_time_start), Toast.LENGTH_SHORT).show();
                            buttonView.setChecked(false);
                        } else {
                            expandTimeBtn.setText(endBtn.getText().toString());
                        }
                    } else {
                        expandLayput.setVisibility(View.GONE);
                        forjrLayput.setVisibility(View.GONE);
                        afterWorkCheck.setVisibility(View.GONE);
                        beginOverloadCheck.setVisibility(View.GONE);
                        delayJobranCheck.setVisibility(View.GONE);
                        hasBeginOverLoad = false;
                        hasDelayJobran = false;
                        beginOverloadCheck.setChecked(false);
                        delayJobranCheck.setChecked(false);
                        forjrLayput.getChildAt(0).setVisibility(View.INVISIBLE);
                        expandTimeBtn.setText(getActivity().getResources().getString(R.string.expand_time_btn));
                        forjeTimeBtn.setText(endBtn.getText().toString());
                    }
                }
            });
            expandTimeBtn.setEnabled(false);
            expandTimeBtn.setBackgroundColor(getResources().getColor(R.color.text_color));
            afterWorkCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (!isChecked) {
                        expandTimeBtn.setEnabled(false);
                        //expandTimeBtn.setBackgroundResource(0);
                        expandTimeBtn.setBackgroundColor(getResources().getColor(R.color.text_color));
                        if (endBtn.getText().toString().isEmpty()) {
                            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.select_end_time_start), Toast.LENGTH_SHORT).show();
                            buttonView.setChecked(false);
                        } else {

                            expandTimeBtn.setText(endBtn.getText().toString());
                        }
                    } else {
                        expandTimeBtn.setBackgroundResource(R.drawable.button_background_dark);
                        //expandTimeBtn.setBackgroundColor(0);
                        expandTimeBtn.setEnabled(true);
                        expandTimeBtn.setText(getActivity().getResources().getString(R.string.expand_time_btn));
                    }
                }
            });


            beginOverloadCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    hasBeginOverLoad = isChecked;
                }
            });


            delayJobranCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    hasDelayJobran = isChecked;
                }
            });
            ImageView okDialog = (ImageView) subDialog.findViewById(R.id.check_btn);
            okDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    SubShiftModel model = new SubShiftModel();
                    model.setIs_advances(isAdvance);
                    String res = validateShiftTime(startBtn.getText().toString(), endBtn.getText().toString());
                    if (!res.isEmpty()) {
                        Toast.makeText(getActivity(), res, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int result = validateStartEndTime();
                    if (result == START_GREATER_THAN_END) {
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.start_gt_end_msg), Toast.LENGTH_SHORT).show();
                        return;
                    } else if (result == TIME_ERROR_STARTEND_NOTFILL) {
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.endtime_insert_msg) +
                                System.getProperty("line.separator") + getResources().getString(R.string.starttime_insert_msg), Toast.LENGTH_SHORT).show();
                        return;
                    } else if (result == TIME_ERROR_START_NOTFILL) {
                        Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.starttime_insert_msg), Toast.LENGTH_SHORT).show();
                        return;
                    } else {
                        model.setStartTime(startBtn.getText().toString());
                        model.setEndTime(endBtn.getText().toString());
                        model.setHasEzafe(isEzafeCheck.isChecked());
                        model.setEnd_overtime_afterend(afterWorkCheck.isChecked());
                        model.setHas_start_overtime(hasBeginOverLoad);
                        model.setCoverable_delay(hasDelayJobran);
                        if (validateTime(delayTimeBtn.getText().toString())) {
                            if (!validatePermitedStartTime(startBtn.getText().toString(), endBtn.getText().toString(),
                                    delayTimeBtn.getText().toString())) {
                                //Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.permittedstart_incorrect_msg), Toast.LENGTH_SHORT).show();
                                return;
                            }
                            model.setStartDelayTime(delayTimeBtn.getText().toString());
                        } else {
                            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.permittedstart_insert_msg), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (validateTime(expandTimeBtn.getText().toString())) {
                            if (!validatePermittedEndTime(startBtn.getText().toString(), endBtn.getText().toString(),
                                    expandTimeBtn.getText().toString())) {
                                return;
                            }
                            model.setStartEzafeTime(expandTimeBtn.getText().toString());
                        } else {
                            if (isEzafeCheck.isChecked()) {
                                Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.overtime_insert_msg), Toast.LENGTH_SHORT).show();
                                return;
                            }
                        }
                        if (isEzafeCheck.isChecked()) {
                            if (validateTime(forjeTimeBtn.getText().toString())) {
                                if (!validateForje(startBtn.getText().toString(), endBtn.getText().toString(),
                                        forjeTimeBtn.getText().toString())) {
                                    return;
                                }
                                model.setForjeTime(forjeTimeBtn.getText().toString());
                            } else {
                                model.setForjeTime("23:59");
                            }
                        }


                        if (isEdit) {
                            if (editPos >= 0) {
                                data.set(editPos, model);
                            }
                        } else {
                            if (data != null) {
                                data.add(model);
                            } else {
                                data = new ArrayList<SubShiftModel>();
                                data.add(model);
                            }

                        }

                        setRecycler();
                        isEdit = false;
                        isAdvance = false;
                        subDialog.dismiss();
                    }
                }
            });

            timeWidthTxt = (TextView) subDialog.findViewById(R.id.timewidth_txt);
            timeWidthTxt.setText("09:00");
            if (isEdit) {
                startBtn.setText(editModel.getStartTime());
                startLayput.getChildAt(0).setVisibility(View.VISIBLE);
                endLayput.getChildAt(0).setVisibility(View.VISIBLE);
                endBtn.setText(editModel.getEndTime());
                String[] startSplit = startBtn.getText().toString().split(":");
                String[] endSplit = endBtn.getText().toString().split(":");
                Calendar startCal = Calendar.getInstance(Locale.US);
                startCal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(startSplit[0]));
                startCal.set(Calendar.MINUTE, Integer.parseInt(startSplit[1]));

                Calendar endCal = Calendar.getInstance(Locale.US);
                endCal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(endSplit[0]));
                endCal.set(Calendar.MINUTE, Integer.parseInt(endSplit[1]));

                long millis = endCal.getTimeInMillis() - startCal.getTimeInMillis();
                int Hours = (int) (millis / (1000 * 60 * 60));
                int Mins = (int) (millis % (1000 * 60 * 60)) / (1000 * 60);
                String diff = Hours + ":" + Mins;
                timeWidthTxt.setText(diff);

                if (editModel.getStartDelayTime() != null && !editModel.getStartDelayTime().isEmpty()) {
                    delayTimeBtn.setText(editModel.getStartDelayTime());
                    delayLayput.getChildAt(0).setVisibility(View.VISIBLE);
                }

                isEzafeCheck.setChecked(editModel.isHasEzafe());
                //afterWorkCheck.setChecked(editModel.isAfterEndShoft());

                if (editModel.getStartEzafeTime() != null && !editModel.getStartEzafeTime().isEmpty()) {
                    expandTimeBtn.setText(editModel.getStartEzafeTime());
                    expandLayput.getChildAt(0).setVisibility(View.VISIBLE);
                }
                if (editModel.getForjeTime() != null && !editModel.getForjeTime().isEmpty()) {
                    forjeTimeBtn.setText(editModel.getForjeTime());
                    forjrLayput.getChildAt(0).setVisibility(View.VISIBLE);
                }

            }
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(subDialog.getWindow().getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.MATCH_PARENT;
            subDialog.show();
            subDialog.getWindow().setAttributes(lp);
        }
    }

    private String validateShiftTime(String start, String end) {
        String errorMsg = "";
        boolean isError = true;
        int startTime = 0, endTime = 0;
        try {
            startTime = Integer.parseInt(start.replace(":", ""));
        } catch (NumberFormatException e1) {
            errorMsg = errorMsg + System.getProperty("line.separator") + getResources().getString(R.string.starttime_insert_msg);
            //Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.starttime_insert_msg), Toast.LENGTH_SHORT).show();
            isError = false;
        }
        try {
            endTime = Integer.parseInt(end.replace(":", ""));
        } catch (NumberFormatException e1) {
            errorMsg = errorMsg + System.getProperty("line.separator") + getResources().getString(R.string.endtime_insert_msg);
            //Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.endtime_insert_msg), Toast.LENGTH_SHORT).show();
            isError = false;
        }

        if (data != null && data.size() > 0) {
            for (int i = 0; i < data.size(); i++) {
                if ((isEdit && i != editPos) || !isEdit) {
                    SubShiftModel model = data.get(i);

                    int startOldTime = Integer.parseInt(model.getStartTime().replace(":", ""));
                    int endOldTime = Integer.parseInt(model.getEndTime().replace(":", ""));
                    //TODO: CHECK SHIFT FORJE TIME
                    if (model.isHasEzafe()) {
                        if (model.getForjeTime() != null) {
                            int frj = Integer.parseInt(model.getForjeTime().replace(":", ""));
                            if (startTime <= frj && endTime >= frj) {
                                errorMsg = errorMsg + System.getProperty("line.separator") + getResources().getString(R.string.start_time_forje);
                                isError = false;
                            }
                        }
                    }
                    if (isEzafeCheck.isChecked() && validateTime(forjeTimeBtn.getText().toString())) {
                        int frj2 = Integer.parseInt(forjeTimeBtn.getText().toString().replace(":", ""));
                        if ((frj2 >= startOldTime && frj2 <= endOldTime) || (frj2 > startOldTime && frj2 >= endOldTime &&
                                Integer.parseInt(end.replace(":", "")) < startOldTime)) {
                            errorMsg = errorMsg + System.getProperty("line.separator") + getResources().getString(R.string.new_time_forje);
                            isError = false;
                        }
                    }

                    if (startTime >= startOldTime && startTime <= endOldTime) {
                        errorMsg = errorMsg + System.getProperty("line.separator") + getResources().getString(R.string.start_time_reset_start);
                        //Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.start_time_reset_start), Toast.LENGTH_SHORT).show();
                        isError = false;
                    }
                    if (endTime >= startOldTime && endTime <= endOldTime) {
                        errorMsg = errorMsg + System.getProperty("line.separator") + getResources().getString(R.string.end_time_reset_start);
                        //Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.end_time_reset_start), Toast.LENGTH_SHORT).show();
                        isError = false;
                    }
                }

            }
        }
        return errorMsg;
    }

    private boolean validatePermitedStartTime(String start, String end, String permitedStart) {
        int startTime = Integer.parseInt(start.replace(":", ""));
        int endTime = Integer.parseInt(end.replace(":", ""));
        int permitedTime = Integer.parseInt(permitedStart.replace(":", ""));

        /*if (permitedTime < startTime && permitedTime > endTime){
            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.permittedstart_incorrect_msg), Toast.LENGTH_SHORT).show();
            return false;
            //
        }else*/
        if (permitedTime < startTime && permitedTime < endTime) {
            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.permittedstart_incorrect_msg2), Toast.LENGTH_SHORT).show();
            return false;
        } else if (permitedTime > startTime && permitedTime >= endTime) {
            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.permittedstart_incorrect_msg3), Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private boolean validatePermittedEndTime(String start, String end, String ezafeTime) {
        int startTime = Integer.parseInt(start.replace(":", ""));
        int endTime = Integer.parseInt(end.replace(":", ""));
        int permitedTime = Integer.parseInt(ezafeTime.replace(":", ""));

        if (permitedTime < endTime) {
            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.overtime_incorrect_msg), Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private boolean validateForje(String start, String end, String forjeTimeBtn) {
        int startTime = Integer.parseInt(start.replace(":", ""));
        int endTime = Integer.parseInt(end.replace(":", ""));
        int permitedTime = Integer.parseInt(forjeTimeBtn.replace(":", ""));
        int ezaf = Integer.parseInt(expandTimeBtn.getText().toString().replace(":", ""));
        if (permitedTime < endTime) {
            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.shift_forjetime_error_msg), Toast.LENGTH_SHORT).show();
            return false;
        }

        if (isEzafeCheck.isChecked() && permitedTime <= ezaf) {
            Toast.makeText(getActivity().getApplicationContext(), getResources().getString(R.string.ezafe_time_forje), Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private int validateStartEndTime() {
        String[] startSplit = startBtn.getText().toString().split(":");
        String[] endSplit = endBtn.getText().toString().split(":");

        if (startSplit.length <= 1 && endSplit.length <= 1) {
            return TIME_ERROR_STARTEND_NOTFILL;
        }

        if (startSplit.length <= 1) {
            return TIME_ERROR_START_NOTFILL;
        }


        if (endSplit.length <= 1) {
            return TIME_ERROR_END_NOTFILL;
        }
        //
        Calendar startCal = Calendar.getInstance(Locale.US);
        startCal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(startSplit[0]));
        startCal.set(Calendar.MINUTE, Integer.parseInt(startSplit[1]));

        Calendar endCal = Calendar.getInstance(Locale.US);
        endCal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(endSplit[0]));
        endCal.set(Calendar.MINUTE, Integer.parseInt(endSplit[1]));

        if (startCal.getTimeInMillis() > endCal.getTimeInMillis()) {
            return START_GREATER_THAN_END;
        }

        long millis = endCal.getTimeInMillis() - startCal.getTimeInMillis();
        int Hours = (int) (millis / (1000 * 60 * 60));
        int Mins = (int) (millis % (1000 * 60 * 60)) / (1000 * 60);
        String diff = Hours + ":" + Mins;
        timeWidthTxt.setText(diff);
        return CURRECT_TIME;
    }

    private boolean validateTime(String time) {
        String[] startSplit = time.split(":");
        if (startSplit.length <= 1) {
            return false;
        }
        return true;
    }

    private void showDatePicker(final LinearLayout clickedBtn, final boolean isStartTime, final boolean isEndTime) {
        if (isAdded()) {
            datadialog = new Dialog(getActivity());
            datadialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            datadialog.setContentView(R.layout.time_picker_dialog);

            ViewGroup view = (ViewGroup) datadialog.getWindow().getDecorView();
            AppHelper.changeFont(view);

            picker = (TimePicker) datadialog.findViewById(R.id.timePicker1);
        /*if (Build.VERSION.SDK_INT == 21 || Build.VERSION.SDK_INT == 22) {
            picker = (TimePicker) dialog.findViewById(R.id.timePicker2);
            dialog.findViewById(R.id.timePicker2).setVisibility(View.VISIBLE);
            dialog.findViewById(R.id.timePicker1).setVisibility(View.GONE);
        } else {
            picker = (TimePicker) dialog.findViewById(R.id.timePicker1);
            dialog.findViewById(R.id.timePicker1).setVisibility(View.VISIBLE);
            dialog.findViewById(R.id.timePicker2).setVisibility(View.GONE);
        }*/
            picker.setIs24HourView(true);
            set_timepicker_text_colour(picker);
            String time = ((AppCompatButton) clickedBtn.getChildAt(1)).getText().toString();
            String[] times = time.split(":");
            if (times.length > 1) {
                int oldH = Integer.parseInt(times[0]);
                int oldM = Integer.parseInt(times[1]);
                picker.setCurrentHour(oldH);
                picker.setCurrentMinute(oldM);
            }
            ImageView closeDialog = (ImageView) datadialog.findViewById(R.id.time_clos_btn);
            closeDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    datadialog.dismiss();
                }
            });

            ImageView okDialog = (ImageView) datadialog.findViewById(R.id.time_check_btn);
            okDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int hour = picker.getCurrentHour();
                    int min = picker.getCurrentMinute();
                    String hourSt = String.valueOf(hour);
                    String minSt = String.valueOf(min);
                    if (hourSt.length() == 1) {
                        hourSt = "0" + hourSt;
                    }
                    if (minSt.length() == 1) {
                        minSt = "0" + minSt;
                    }
                    ((AppCompatButton) clickedBtn.getChildAt(1)).setText(hourSt + ":" + minSt);
                    if (isStartTime) {
                        delayTimeBtn.setText(hourSt + ":" + minSt);
                    }
                    if (isEndTime) {
                        if (!afterWorkCheck.isChecked()) {
                            expandTimeBtn.setText(hourSt + ":" + minSt);
                            forjeTimeBtn.setText(hourSt + ":" + minSt);
                        }

                    }
                    //clickedBtn.getChildAt(0).setVisibility(View.VISIBLE);
                    validateStartEndTime();
                    datadialog.dismiss();
                }
            });

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(datadialog.getWindow().getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            datadialog.show();
            datadialog.getWindow().setAttributes(lp);
        }
    }

    private void set_timepicker_text_colour(TimePicker time_picker) {
        Resources system = Resources.getSystem();
        int hour_numberpicker_id = system.getIdentifier("hour", "id", "android");
        int minute_numberpicker_id = system.getIdentifier("minute", "id", "android");
        int ampm_numberpicker_id = system.getIdentifier("amPm", "id", "android");

        NumberPicker hour_numberpicker = (NumberPicker) time_picker.findViewById(hour_numberpicker_id);
        NumberPicker minute_numberpicker = (NumberPicker) time_picker.findViewById(minute_numberpicker_id);
        NumberPicker ampm_numberpicker = (NumberPicker) time_picker.findViewById(ampm_numberpicker_id);
        if (hour_numberpicker != null) {
            set_numberpicker_text_colour(hour_numberpicker);
        }
        if (minute_numberpicker != null) {
            set_numberpicker_text_colour(minute_numberpicker);
        }
        if (ampm_numberpicker != null) {
            set_numberpicker_text_colour(ampm_numberpicker);
        }
    }

    private void set_numberpicker_text_colour(NumberPicker number_picker) {
        final int count = number_picker.getChildCount();
        final int color = getResources().getColor(R.color.text_color);


        for (int i = 0; i < count; i++) {
            View child = number_picker.getChildAt(i);
            AppHelper.changeNumericFont(child);
            try {
                Field wheelpaint_field = number_picker.getClass().getDeclaredField("mSelectorWheelPaint");
                wheelpaint_field.setAccessible(true);
                ((Paint) wheelpaint_field.get(number_picker)).setTypeface(DingApplication.getInstance().getCustomFontFarsiDigit());
                ((Paint) wheelpaint_field.get(number_picker)).setColor(color);
                if (child instanceof EditText) {
                    ((EditText) child).setTextColor(color);
                    ((EditText) child).setTypeface(DingApplication.getInstance().getCustomFontFarsiDigit());
                } else if (child instanceof TextView) {
                    ((TextView) child).setTextColor(color);
                    ((TextView) child).setTypeface(DingApplication.getInstance().getCustomFontFarsiDigit());
                }

                number_picker.invalidate();
            } catch (NoSuchFieldException e) {
                Log.w("setNumberTextColor", e);
            } catch (IllegalAccessException e) {
                Log.w("setNumberextColor", e);
            } catch (IllegalArgumentException e) {
                Log.w("setNumberextColor", e);
            } catch (ClassCastException ex) {
                ex.printStackTrace();
            }
        }
    }

    @Override
    public void onPause() {
        if (fancyShowCaseView0 != null && fancyShowCaseView0.isShown()) {
            fancyShowCaseView0.removeView();
        }
        if (fancyShowCaseView1 != null && fancyShowCaseView1.isShown()) {
            fancyShowCaseView1.removeView();
        }
        if (fancyShowCaseView2 != null && fancyShowCaseView2.isShown()) {
            fancyShowCaseView2.removeView();
        }
        if (fancyShowCaseView3 != null && fancyShowCaseView3.isShown()) {
            fancyShowCaseView3.removeView();
        }
        if (fancyShowCaseView4 != null && fancyShowCaseView4.isShown()) {
            fancyShowCaseView4.removeView();
        }
        if (fancyShowCaseView5 != null && fancyShowCaseView5.isShown()) {
            fancyShowCaseView5.removeView();
        }


        if (subDialog != null && subDialog.isShowing())
            subDialog.dismiss();
        if (ydialog != null && ydialog.isShowing())
            ydialog.dismiss();
        if (datadialog != null && datadialog.isShowing())
            datadialog.dismiss();
        if (mdialog != null && mdialog.isShowing())
            mdialog.dismiss();
        if (hdialog != null && hdialog.isShowing())
            hdialog.dismiss();
        super.onPause();
    }
}
