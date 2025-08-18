package com.example.test;

import android.app.Activity;
import android.content.res.AssetManager;
import android.os.Bundle;
import android.util.Log;

import com.github.barteksc.pdfviewer.PDFView;
import com.topwise.cloudpostest.R;

import java.io.IOException;
import java.util.Locale;

/**
 * 显示说明文档
 *
 * @author xukun
 * @version 1.0.0
 * @date 18-6-29
 */

public class DocumentActivity extends Activity {

    private static final String TAG = DocumentActivity.class.getSimpleName();
    private static final String CHINESE_TAG = "zh";
    private static final String ENGLISH_DOC_PATH = "document/topwiseSDKInterfaceV1.0.pdf";
    private static final String CHINESE_DOC_PATH = "document/鼎智通讯USDK接口文档V1.0.pdf";

    private PDFView mPDFView;

    @Override
    protected void onCreate( Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document);
        mPDFView = findViewById(R.id.pdfView);

        String language = Locale.getDefault().getLanguage();
        Log.d(TAG, "language: " + language);

        try {
            if (!CHINESE_TAG.equals(language)) {
                mPDFView.fromStream(getAssets().open(ENGLISH_DOC_PATH))
                        .defaultPage(0)
                        .enableDoubletap(true)
                        .swipeHorizontal(false)
                        .enableSwipe(true)
                        .load();
            } else {
                mPDFView.fromStream(getAssets().open(CHINESE_DOC_PATH))
                        .defaultPage(0)
                        .enableDoubletap(true)
                        .swipeHorizontal(false)
                        .enableSwipe(true)
                        .load();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
