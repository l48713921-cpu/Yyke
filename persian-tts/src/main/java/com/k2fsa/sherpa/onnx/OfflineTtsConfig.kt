package com.k2fsa.sherpa.onnx

import android.content.Context
import androidx.annotation.Keep

@Keep
data class OfflineTtsConfig(
    var model: OfflineTtsModelConfig,
    var ruleFsts: String = "",
    var ruleFars: String = "",
    var maxNumSentences: Int = 3
) {
    companion object {
        fun build(context: Context, debug: Boolean = false, maxNumSentences: Int = 3, voice: String = "gyro"): OfflineTtsConfig {
            val modelDirName = if (voice == "mana") "vits-piper-fa_IR-mana-medium" else "vits-piper-fa_IR-gyro-medium"
            val modelName = if (voice == "mana") "fa_IR-mana-medium.onnx" else "fa_IR-gyro-medium.onnx"
            val modelDir = "${Utils.copyDataDir(context, modelDirName)}/$modelDirName"
            val dataDir = "${Utils.copyDataDir(context, "espeak-ng-data")}/espeak-ng-data"
            return OfflineTtsConfig(
                model = OfflineTtsModelConfig(
                    vits = OfflineTtsVitsModelConfig(
                        model = "$modelDir/$modelName",
                        lexicon = "$modelDir/",
                        tokens = "$modelDir/tokens.txt",
                        dataDir = dataDir
                    ),
                    debug = debug
                ),
                maxNumSentences = maxNumSentences
            )
        }
    }
}