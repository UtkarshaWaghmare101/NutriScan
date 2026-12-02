package com.nutriscan.app.nativecore

object NativeEngine {
    init {
        try {
            System.loadLibrary("nutriscan_native")
        } catch (e: UnsatisfiedLinkError) {
            e.printStackTrace()
        }
    }

    external fun sanitizePayload(input: String): String

    external fun enqueueScanTask(taskId: String, payload: String): Boolean

    external fun getQueueDepth(): Int

    external fun calculateNativeHealthScore(
        calories: Double,
        sugar: Double,
        sodium: Double,
        saturatedFat: Double,
        protein: Double,
        fiber: Double,
        ingredients: String,
        isDiabetic: Boolean,
        isHypertensive: Boolean,
        isCeliac: Boolean,
        isVegan: Boolean,
        medicines: Array<String>,
        allergies: Array<String>
    ): String
}
