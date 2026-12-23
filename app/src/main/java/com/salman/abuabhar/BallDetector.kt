
package com.salman.abuabhar

import android.graphics.Bitmap
import android.util.Log
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.core.Rect
import org.opencv.imgproc.Imgproc
import org.opencv.core.Size
import kotlin.math.max
import kotlin.math.min

data class DetectedBall(
    val x: Float,
    val y: Float,
    val radius: Float
)

object BallDetector {

    private const val TAG = "SalmanBallDetector"

    fun detect(bitmap: Bitmap): List<DetectedBall> {

        if (bitmap.isRecycled ||
            bitmap.width < 100 ||
            bitmap.height < 100
        ) {
            return emptyList()
        }

        val source = Mat()
        val gray = Mat()
        val circles = Mat()
        var tableArea: Mat? = null

        try {
            Utils.bitmapToMat(bitmap, source)

            if (source.empty()) return emptyList()

            Imgproc.cvtColor(
                source,
                gray,
                Imgproc.COLOR_RGBA2GRAY
            )

            Imgproc.GaussianBlur(
                gray,
                gray,
                Size(9.0, 9.0),
                2.0
            )

            val width = gray.cols()
            val height = gray.rows()

            // Initial estimated table region.
            val left = (width * 0.06).toInt()
            val top = (height * 0.22).toInt()
            val right = (width * 0.80).toInt()
            val bottom = (height * 0.85).toInt()

            val safeLeft = max(0, left)
            val safeTop = max(0, top)
            val safeRight = min(width, right)
            val safeBottom = min(height, bottom)

            val roiWidth = safeRight - safeLeft
            val roiHeight = safeBottom - safeTop

            if (roiWidth <= 0 || roiHeight <= 0) {
                return emptyList()
            }

            tableArea = gray.submat(
                Rect(
                    safeLeft,
                    safeTop,
                    roiWidth,
                    roiHeight
                )
            )

            val minRadius = max(
                3,
                (width * 0.012).toInt()
            )

            val maxRadius = max(
                minRadius + 1,
                (width * 0.045).toInt()
            )

            Imgproc.HoughCircles(
                tableArea,
                circles,
                Imgproc.HOUGH_GRADIENT,
                1.2,
                max(1.0, width * 0.035),
                100.0,
                25.0,
                minRadius,
                maxRadius
            )

            val results = mutableListOf<DetectedBall>()

            for (i in 0 until circles.cols()) {

                val circle = circles.get(0, i)
                    ?: continue

                if (circle.size < 3) continue

                val x = circle[0]
                val y = circle[1]
                val radius = circle[2]

                if (!x.isFinite() ||
                    !y.isFinite() ||
                    !radius.isFinite()
                ) {
                    continue
                }

                if (radius < minRadius ||
                    radius > maxRadius
                ) {
                    continue
                }

                // Reject circles too close to ROI edges.
                if (x - radius < 0 ||
                    y - radius < 0 ||
                    x + radius >= roiWidth ||
                    y + radius >= roiHeight
                ) {
                    continue
                }

                results.add(
                    DetectedBall(
                        x = (x + safeLeft).toFloat(),
                        y = (y + safeTop).toFloat(),
                        radius = radius.toFloat()
                    )
                )
            }

            Log.d(
                TAG,
                "Possible circles detected: ${results.size}"
            )

            return results

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Ball detection failed",
                e
            )

            return emptyList()

        } finally {
            tableArea?.release()
            circles.release()
            gray.release()
            source.release()
        }
    }
}
