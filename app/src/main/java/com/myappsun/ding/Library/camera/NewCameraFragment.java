package com.myappsun.ding.Library.camera;

import static io.fotoapparat.selector.AspectRatioSelectorsKt.standardRatio;
import static io.fotoapparat.selector.JpegQualitySelectorsKt.highestQuality;
import static io.fotoapparat.selector.LensPositionSelectorsKt.front;
import static io.fotoapparat.selector.ResolutionSelectorsKt.lowestResolution;

import android.Manifest;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresPermission;
import androidx.fragment.app.Fragment;

import com.myappsun.ding.R;

import org.jetbrains.annotations.NotNull;

import java.io.File;

import io.fotoapparat.Fotoapparat;
import io.fotoapparat.error.CameraErrorListener;
import io.fotoapparat.exception.camera.CameraException;
import io.fotoapparat.result.PhotoResult;


public class NewCameraFragment extends Fragment {

    private Fotoapparat fotoapparat;
    private String filePath;
    private NewCameraListener newCameraListener;

    @RequiresPermission(Manifest.permission.CAMERA)
    public static NewCameraFragment newInstance(String filePath) {

        Bundle args = new Bundle();
        args.putString("filePath", filePath);
        NewCameraFragment f = new NewCameraFragment();
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        final View v = inflater.inflate(R.layout.camera_fragment_layout, container, false);
        assert getArguments() != null;
        filePath = getArguments().getString("filePath");
        fotoapparat = Fotoapparat.with(requireContext())
                .into(v.findViewById(R.id.camera_view))
                .lensPosition(front())
                .cameraErrorCallback(new CameraErrorListener() {
                    @Override
                    public void onError(@NotNull CameraException e) {
                        newCameraListener.getImageFromCamera(null, true, e.getMessage());
                    }
                })
                .photoResolution(standardRatio(lowestResolution()))
                .jpegQuality(highestQuality())
                .build();
        ImageView takeBtn = v.findViewById(R.id.new_take_btn);
        takeBtn.setOnClickListener(view -> {
            PhotoResult photoResult = fotoapparat.takePicture();
            photoResult.saveToFile(new File(filePath, "dingImage.jpg"));
            photoResult.toPendingResult().whenDone(bitmap -> {
                assert bitmap != null;
                newCameraListener.getImageFromCamera(bitmap.encodedImage, false, filePath + "/dingImage.jpg");
            });
        });
        return v;
    }

    @Override
    public void onStart() {
        super.onStart();
        fotoapparat.start();
    }

    @Override
    public void onStop() {
        super.onStop();
        fotoapparat.stop();
    }

    public void setListener(NewCameraListener newCameraListener) {
        this.newCameraListener = newCameraListener;
    }
}
