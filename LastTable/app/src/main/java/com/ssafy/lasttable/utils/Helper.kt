package com.ssafy.lasttable.utils

import android.content.Context
import android.util.Log
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import java.io.File

object Helper {
    private const val TAG = "LastTable_AI"
    private const val MODEL_FILE_NAME = "gemma-3n-E2B-it-int4.litertlm"
    private var engine: LlmInference? = null
    private var isInitializing = false

    fun initialize(context: Context, onDone: (String) -> Unit) {
        if (engine != null) {
            onDone("사장님 AI가 이미 준비되어 있습니다.")
            return
        }

        if (isInitializing) return

        isInitializing = true

        val modelFile = File(context.filesDir, MODEL_FILE_NAME)

        if (!modelFile.exists()) {
            isInitializing = false
            onDone("모델 파일 없음")
            return

        }

        val options = LlmInference.LlmInferenceOptions.builder()
            .setModelPath(modelFile.absolutePath)
            .setMaxTokens(512)
            .build()

        try {
            Log.d(TAG, "엔진 생성 시작 (Background)...")
            engine = LlmInference.createFromOptions(context, options)
            isInitializing = false
            Log.d(TAG, "엔진 생성 완료")
            onDone("사장님 AI 준비 완료")

        } catch (e: Exception) {
            isInitializing = false
            Log.e(TAG, "엔진 생성 실패: ${e.message}")
            onDone("초기화 실패")
        }
    }

    fun runInference(input: String, resultListener: (String, Boolean) -> Unit) {
        if (engine == null) {
            Log.e(TAG, "엔진이 아직 로드되지 않았습니다.")
            return

        }
        engine?.generateResponseAsync(input, resultListener)
    }
}