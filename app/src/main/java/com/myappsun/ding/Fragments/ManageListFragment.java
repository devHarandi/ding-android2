package com.myappsun.ding.Fragments;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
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
import android.widget.TextView;
import android.widget.Toast;

import com.myappsun.ding.Activities.EmployeeManageActivity;
import com.myappsun.ding.Activities.ManagerActivity;
import com.myappsun.ding.Controlers.GetRegisterControlerListener;
import com.myappsun.ding.Controlers.ManagerControler;
import com.myappsun.ding.DingApplication;
import com.myappsun.ding.Enums.Constants;
import com.myappsun.ding.Enums.EmployeeManageFragmentEnum;
import com.myappsun.ding.Enums.ManageFragmentEnum;
import com.myappsun.ding.Enums.PrefKeyName;
import com.myappsun.ding.Library.catloadinglibrary.CatLoadingView;
import com.myappsun.ding.Model.EmplyeeModel;
import com.myappsun.ding.R;
import com.myappsun.ding.SplashActivity;
import com.myappsun.ding.Utils.AppHelper;
import com.myappsun.ding.Utils.GsonHelper;
import com.myappsun.ding.Utils.ItemClickSupport;
import com.myappsun.ding.Utils.SaveLocalData;
import com.myappsun.ding.View.EmployeeListAdapter;
import com.myappsun.ding.View.MyGridLayoutManager;
import com.nostra13.universalimageloader.utils.DiskCacheUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import me.toptas.fancyshowcase.FancyShowCaseView;
import me.toptas.fancyshowcase.OnViewInflateListener;

/**
 * Created by APPSUN101 on 2017-02-11.
 */

public class ManageListFragment extends Fragment {
    private List<EmplyeeModel> models = new ArrayList<EmplyeeModel>();
    private CatLoadingView mView;
    private RecyclerView employeeList;
    private TextView emptyList;
    private Toolbar toolbar;
    private EmployeeListAdapter listadapter;
    private List<String> imageNames, imageUrl;
    private boolean startGuid = false;
    private boolean refreshState = false;

    private FancyShowCaseView fancyShowCaseView1, fancyShowCaseView2, fancyShowCaseView3;


    public static final ManageListFragment newInstance() {
        ManageListFragment f = new ManageListFragment();
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        final View v = inflater.inflate(R.layout.manage_list_fragment, container, false);
        AppHelper.changeFont(v);
        Log.d("ContextStatus","ManageListFragment");
        mView = new CatLoadingView();
        //mView.setCancelable(false);
        emptyList = (TextView) v.findViewById(R.id.empty_list);
        emptyList.setVisibility(View.VISIBLE);

        employeeList = (RecyclerView) v.findViewById(R.id.employee_list);
        if (DingApplication.getInstance().isManager() && !AppHelper.getTelegramStatus()) {
            SaveLocalData save = new SaveLocalData(getActivity().getApplicationContext());
            //int appCount = save.getIntegerValue(PrefKeyName.APP_RUN_COUNTER.toString());
            /*if (appCount == -1) {
                save.setIntegerValue(PrefKeyName.APP_RUN_COUNTER.toString(), 1);
            }*//* else {
                save.setIntegerValue(PrefKeyName.APP_RUN_COUNTER.toString(), appCount + 1);
            }
            if (appCount == 1) {
                AppHelper.showTelegramDialog(getActivity());
            }*/
           /* if (appCount == 3) {
                save.setIntegerValue(PrefKeyName.APP_RUN_COUNTER.toString(), appCount + 1);
                AppHelper.showTelegramDialog(getActivity());
            }*/
        }


        final SwipeRefreshLayout swipeRefresh = (SwipeRefreshLayout) v.findViewById(R.id.employee_list_swipe_refresh);
        if (swipeRefresh.isRefreshing()) {
            swipeRefresh.setRefreshing(false);
        }
        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                swipeRefresh.setRefreshing(false);
                if (AppHelper.getNodeExpiryDays() <= 0) {
                    showMessageDialog();
                } else {
                    if (!refreshState) {
                        refreshState = true;
                        getNowStatus();
                    }

                }
            }
        });

        toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        final ImageButton refreshBtn = (ImageButton) toolbar.findViewById(R.id.refresh_btn);
        refreshBtn.setVisibility(View.VISIBLE);
        refreshBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View btn) {
                if (AppHelper.getNodeExpiryDays() <= 0) {
                    showMessageDialog();
                } else {
                    if (!refreshState) {
                        refreshState = true;
                        getNowStatus();
                    }
                }
            }
        });
        TextView toolbarTitle = (TextView) toolbar.findViewById(R.id.toolbar_title);
        toolbarTitle.setText(getActivity().getResources().getString(R.string.online_status_title) +
                System.getProperty("line.separator") + DingApplication.getInstance().getNodTitle());
        if (AppHelper.getNodeExpiryDays() <= 0) {
            showMessageDialog();
        } else {
            getNowStatus();
        }

        return v;
    }

    private void showGuideLines() {
        if (isAdded()) {
            if (AppHelper.isViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_MANAGER)) {
                fancyShowCaseView2 = new FancyShowCaseView.Builder(getActivity())
                        .focusOn(toolbar.findViewById(R.id.toggle_drawer))
                        .fitSystemWindows(true)
                        .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                            @Override
                            public void onViewInflated(View view) {
                                ((TextView) view.findViewById(R.id.guid_desc)).setText(DingApplication.getInstance().getContext().getResources().getString(R.string.drawermenu_live_guid));
                                ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());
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

                fancyShowCaseView1 = new FancyShowCaseView.Builder(getActivity())
                        .focusOn(toolbar.findViewById(R.id.refresh_btn))
                        .fitSystemWindows(true)
                        .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                            @Override
                            public void onViewInflated(View view) {
                                ((TextView) view.findViewById(R.id.guid_desc)).setText(DingApplication.getInstance().getContext().getResources().getString(R.string.refresh_live_guid));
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


                if (fancyShowCaseView1 != null) {
                    fancyShowCaseView1.show();
                }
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
                        if (models != null && models.size() > 0) {
                            final EmployeeListAdapter.EmplyeeViewHolder viewHolder = (EmployeeListAdapter.EmplyeeViewHolder) employeeList.findViewHolderForAdapterPosition(0);
                            if (viewHolder != null) {
                                fancyShowCaseView3 = new FancyShowCaseView.Builder(getActivity())
                                        .focusOn(viewHolder.rootView)
                                        .fitSystemWindows(true)
                                        .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                                            @Override
                                            public void onViewInflated(View view) {
                                                ((TextView) view.findViewById(R.id.guid_desc)).setText(DingApplication.getInstance().getContext().getResources().getString(R.string.list_live_guid));
                                                ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());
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
                            }

                        } else {
                            fancyShowCaseView3 = new FancyShowCaseView.Builder(getActivity())
                                    .focusOn(employeeList)
                                    .fitSystemWindows(true)
                                    .customView(R.layout.custom_showcase_view, new OnViewInflateListener() {
                                        @Override
                                        public void onViewInflated(View view) {
                                            ((TextView) view.findViewById(R.id.guid_desc)).setText(DingApplication.getInstance().getContext().getResources().getString(R.string.list_live_guid));
                                            ((TextView) view.findViewById(R.id.guid_desc)).setTypeface(DingApplication.getInstance().getCustomFont());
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
                        }

                        if (fancyShowCaseView3 != null) {
                            fancyShowCaseView3.show();
                        }
                        fancyShowCaseView3.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (fancyShowCaseView3 != null && fancyShowCaseView3.isShown()) {
                                    fancyShowCaseView3.removeView();
                                }
                                AppHelper.SetViewTourGuid(PrefKeyName.VIEW_TOUR_GUID_MANAGER);
                            }
                        });
                    }
                });
            }
        }
    }


    private void getNowStatus() {
        if (isAdded()) {
            String token = DingApplication.getInstance().getToken();
            int nodid = DingApplication.getInstance().getNodId();

            if (nodid >= 0) {
                Fragment frag = getActivity().getSupportFragmentManager().findFragmentByTag("MVIEW_SHOW");
                if (frag != null) {
                    getActivity().getSupportFragmentManager().beginTransaction().remove(frag).commit();
                }

                if (mView != null && mView.isVisible()) {
                    mView.dismiss();
                    if (!mView.isAdded())
                        mView.show(getActivity().getSupportFragmentManager(), "MVIEW_SHOW");
                } else if (mView != null && !mView.isVisible()) {
                    if (!mView.isAdded())
                        mView.show(getActivity().getSupportFragmentManager(), "MVIEW_SHOW");
                }
                ManagerControler.getLiveList(token, nodid, new GetRegisterControlerListener() {
                    @Override
                    public void onRegisterResultListener(boolean error, String message) {
                        try {
                            if (mView != null) {
                                mView.dismiss();
                            }

                            refreshState = false;
                            if (error) {
                                emptyList.setText(getActivity().getResources().getString(R.string.check_net_msg));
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
                            } else {
                                try {
                                    imageUrl = new ArrayList<String>();
                                    JSONObject objects = new JSONObject(message);
                                    JSONArray arrays = objects.getJSONArray("items");
                                    if (arrays.length() > 0) {
                                        emptyList.setVisibility(View.GONE);
                                        models.clear();
                                        for (int i = 0; i < arrays.length(); i++) {
                                            JSONObject obj = arrays.getJSONObject(i);
                                            EmplyeeModel model = (new GsonHelper<EmplyeeModel>()).ConvertStringToModel(obj.toString(), EmplyeeModel.class);
                                            models.add(model);
                                            if (model.getTelegram_photo_key() != null && !model.getTelegram_photo_key().isEmpty()) {
                                                String finalurl = DingApplication.getInstance().getBaseUrl(0) + String.format(Constants.URL_GET_IMAGE, model.getTelegram_photo_key());
                                                imageUrl.add(finalurl);
                                            }

                                        }
                                        showList();
                                    } else {
                                        emptyList.setText(getActivity().getResources().getString(R.string.empty_list));
                                        emptyList.setVisibility(View.VISIBLE);
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            }
                        } catch (Exception ex) {

                        }

                    }
                });
            } else {
                emptyList.setText(getActivity().getResources().getString(R.string.empty_list));
                emptyList.setVisibility(View.VISIBLE);
            }
        }
    }

    private void showList() {
        if (isAdded()) {
            if (models.size() > 0) {

                emptyList.setVisibility(View.GONE);
                listadapter = new EmployeeListAdapter(models, getActivity().getApplicationContext());
                employeeList.setAdapter(listadapter);
                MyGridLayoutManager llm = new MyGridLayoutManager(getActivity().getApplicationContext());
                llm.setOrientation(LinearLayoutManager.VERTICAL);
                employeeList.setLayoutManager(llm);
                ItemClickSupport.addTo(employeeList).setOnItemClickListener(new ItemClickSupport.OnItemClickListener() {
                    @Override
                    public void onItemClicked(RecyclerView recyclerView, int position, View v) {
                        String data = String.valueOf(models.get(position).getId());
                        if (DingApplication.getInstance().isManager()) {
                            ((ManagerActivity) getActivity()).changeFragment(ManageFragmentEnum.MANAGE_LIVE_DETAILES_FRAGMENT, data);
                        } else {
                            ((EmployeeManageActivity) getActivity()).changeFragment(EmployeeManageFragmentEnum.MANAGE_LIVE_DETAILES_FRAGMENT, data);
                        }

                    }
                });
                cleareImageCache();
                if (!startGuid) {
                    startGuid = true;
                    showGuideLines();
                }
            } else {
                emptyList.setVisibility(View.VISIBLE);
                if (!startGuid) {
                    startGuid = true;
                    showGuideLines();
                }
            }
        }
        /*Toast toast = Toast.makeText(getActivity(),"این برای تست است",Toast.LENGTH_LONG);
        LayoutInflater inflater = getActivity().getLayoutInflater();
        View layout = toast.getView();
        layout.setBackgroundResource(R.color.colorPrimary);
        TextView vText = (TextView) layout.findViewById(android.R.id.message);
        vText.setTextColor(getResources().getColor(R.color.dark_text_color));
        vText.setTypeface(DingApplication.getInstance().getCustomFont());
        toast.setGravity(Gravity.CENTER_VERTICAL, 0, 0);
        toast.show();*/
    }

    private void cleareImageCache() {
        //imageNames

        imageNames = new ArrayList<String>();
        for (int j = 0; j < imageUrl.size(); j++) {
            File f = DiskCacheUtils.findInCache(imageUrl.get(j),
                    DingApplication.getInstance().getUniversalImageLoader().getDiskCache());
            imageNames.add(f.getName());
        }

        File dir = getActivity().getCacheDir();
        if (dir != null && dir.isDirectory()) {
            File[] listOfFiles = dir.listFiles();
            for (int i = 0; i < listOfFiles.length; i++) {
                if (listOfFiles[i].isFile() && !imageNames.contains(listOfFiles[i].getName())) {
                    listOfFiles[i].delete();
                }
            }
        }
    }

    private void showMessageDialog() {
        if (isAdded()) {
            final Dialog dialog = new Dialog(getActivity());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.employe_message_dialog);

            AppCompatButton okBtn = (AppCompatButton) dialog.findViewById(R.id.ok_btn);
            okBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });
            TextView messageTxt = (TextView) dialog.findViewById(R.id.message_txt);

            String messageString = String.format(getActivity().getResources().getString(R.string.unit_expire_message),
                    DingApplication.getInstance().getNodTitle());
            messageTxt.setText(messageString);

            //messageTxt.setText("اعتبار واحد " + DingApplication.getInstance().getNodTitle() + " به اتمام رسیده است.");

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
                        getActivity().onBackPressed();
                    }

                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public void onPause() {
        if (fancyShowCaseView1 != null && fancyShowCaseView1.isShown()) {
            fancyShowCaseView1.removeView();
        }
        if (fancyShowCaseView2 != null && fancyShowCaseView2.isShown()) {
            fancyShowCaseView2.removeView();
        }
        if (fancyShowCaseView3 != null && fancyShowCaseView3.isShown()) {
            fancyShowCaseView3.removeView();
        }
        if (mView != null && mView.isVisible()) {
            mView.dismiss();
        }
        super.onPause();
    }
}
