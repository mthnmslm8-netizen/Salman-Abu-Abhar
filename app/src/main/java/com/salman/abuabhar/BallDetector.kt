package com.salman.abuabhar

import android.graphics.Bitmap
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.core.Rect
import org.opencv.imgproc.Imgproc

data class DetectedBall(
    val x: Float,
    val y: Float,
    val radius: Float
)

object BallDetector {

    fun detect(bitmap: Bitmap): List<DetectedBall> {

        val source = Mat()
        val gray = Mat()
        val circles = Mat()
        var tableArea: Mat? = null

        try {
            Utils.bitmapToMat(bitmap, source)

            Imgproc.cvtColor(
                source,
                gray,
                Imgproc.COLOR_RGBA2GRAY
            )

            Imgproc.GaussianBlur(
                gray,
                gray,
                org.opencv.core.Size(9.0, 9.0),
                2.0
            )

            val width = gray.cols()
            val height = gray.rows()

            val left = (width * 0.06).toInt()
            val top = (height * 0.22).toInt()
            val right = (width * 0.80).toInt()
            val bottom = (height * 0.85).toInt()

            val rect = Rect(
                left,
                top,
                right - left,
                bottom - top
            )

            tableArea = gray.submat(rect)

            val minRadius = (width * 0.012).toInt()
            val maxRadius = (width * 0.045).toInt()

            Imgproc.HoughCircles(
                tableArea,
                circles,
                Imgproc.HOUGH_GRADIENT,
                1.2,
                width * 0.035,
                100.0,
                18.0,
                minRadius,
                maxRadius
            )

            val results = mutableListOf<DetectedBall>()

            for (i in 0 until circles.cols()) {
                val circle = circles.get(0, i) ?: continue

                if (circle.size >= 3) {
                    results.add(
                        DetectedBall(
                            x = (circle[0] + left).toFloat(),
                            y = (circle[1] + top).toFloat(),
                            radius = circle[2].toFloat()
                        )
                    )
                }
            }

            return results

        } finally {
            tableArea?.release()
            circles.release()
            gray.release()
            source.release()
        }
    }
}
