package com.myappsun.ding.Library.camera;

public interface NewCameraListener {
    void getImageFromCamera(byte[] imageByte,boolean hasError,String filePath);
}
