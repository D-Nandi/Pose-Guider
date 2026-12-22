package com.poseguider.app.ui.camera.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import com.poseguider.app.data.poses.PoseCatalog
import com.poseguider.app.domain.model.PoseGuide

/**
 * High-fidelity artistic vector contour line-art models matching the user's design reference screenshots:
 * - "Coffee break Mood ☕" (Image 4: young man sitting with chin on hand, holding iced coffee with straw, shirt collar, watch)
 * - "Midnight Runway ✨" (Image 1: walking fashion stride, jacket slung casually over shoulder, tilted head)
 * - "City Chill Lean 🎧" (Image 1: relaxed lean against support, headphones, drink in hand)
 * - "Cool Car Lean Pose 🚗" (Image 1: relaxed lean on car, hand near pocket, stretched leg)
 */
object ArtisticPoseContours {

    /**
     * Builds the artistic line-art contour path scaled to (canvasWidth, canvasHeight).
     * Normalizes paths defined on a 1000 x 1000 coordinate grid to the view canvas.
     */
    fun createContourPath(guideId: String, width: Float, height: Float, isFrontCamera: Boolean): Path {
        val path = Path()

        // Scaling factors
        val scaleX = width / 1000f
        val scaleY = height / 1000f

        fun pt(x: Float, y: Float): Offset {
            val mappedX = if (isFrontCamera) (1000f - x) * scaleX else x * scaleX
            return Offset(mappedX, y * scaleY)
        }

        when (guideId) {
            "pose_coffee_break", "pose_cafe_01", "default_standing" -> {
                // "Coffee break Mood ☕" (Aesthetic Sitting Cafe Pose from Image 4)
                // 1. Hair & Head Silhouette
                val h1 = pt(470f, 290f); val h2 = pt(400f, 310f); val h3 = pt(330f, 370f)
                val h4 = pt(300f, 440f); val h5 = pt(350f, 430f); val h6 = pt(420f, 420f)
                val h7 = pt(470f, 380f); val h8 = pt(550f, 340f); val h9 = pt(580f, 380f)
                val h10 = pt(600f, 440f); val h11 = pt(570f, 470f); val h12 = pt(520f, 490f)

                path.moveTo(h1.x, h1.y)
                path.cubicTo(h2.x, h2.y, h3.x, h3.y, h4.x, h4.y)
                path.cubicTo(h5.x, h5.y, h6.x, h6.y, h7.x, h7.y)
                path.cubicTo(h8.x, h8.y, h9.x, h9.y, h10.x, h10.y)
                path.cubicTo(h11.x, h11.y, h12.x, h12.y, pt(490f, 510f).x, pt(490f, 510f).y)

                // Face / Jawline resting on hand
                path.moveTo(pt(400f, 420f).x, pt(400f, 420f).y)
                path.cubicTo(pt(410f, 470f).x, pt(410f, 470f).y, pt(430f, 510f).x, pt(430f, 510f).y, pt(480f, 520f).x, pt(480f, 520f).y)

                // Right Arm supporting Chin (Hand, Knuckles & Elbow)
                path.moveTo(pt(480f, 520f).x, pt(480f, 520f).y)
                path.cubicTo(pt(450f, 530f).x, pt(450f, 530f).y, pt(410f, 530f).x, pt(410f, 530f).y, pt(390f, 500f).x, pt(390f, 500f).y)
                path.cubicTo(pt(370f, 480f).x, pt(370f, 480f).y, pt(340f, 500f).x, pt(340f, 500f).y, pt(340f, 530f).x, pt(340f, 530f).y)
                path.cubicTo(pt(330f, 580f).x, pt(330f, 580f).y, pt(320f, 650f).x, pt(320f, 650f).y, pt(310f, 720f).x, pt(310f, 720f).y)

                // Forearm angle
                path.moveTo(pt(410f, 540f).x, pt(410f, 540f).y)
                path.cubicTo(pt(390f, 620f).x, pt(390f, 620f).y, pt(370f, 690f).x, pt(370f, 690f).y, pt(350f, 740f).x, pt(350f, 740f).y)

                // Shirt Collar & Shoulders
                path.moveTo(pt(500f, 510f).x, pt(500f, 510f).y)
                path.lineTo(pt(550f, 540f).x, pt(550f, 540f).y)
                path.lineTo(pt(660f, 500f).x, pt(660f, 500f).y)
                path.cubicTo(pt(710f, 530f).x, pt(710f, 530f).y, pt(760f, 570f).x, pt(760f, 570f).y, pt(800f, 640f).x, pt(800f, 640f).y)

                // Shirt fold lines & torso
                path.moveTo(pt(540f, 560f).x, pt(540f, 560f).y)
                path.cubicTo(pt(620f, 630f).x, pt(620f, 630f).y, pt(640f, 710f).x, pt(640f, 710f).y, pt(660f, 800f).x, pt(660f, 800f).y)

                // Left Arm reaching forward with Wristwatch
                path.moveTo(pt(750f, 660f).x, pt(750f, 660f).y)
                path.cubicTo(pt(690f, 710f).x, pt(690f, 710f).y, pt(580f, 740f).x, pt(580f, 740f).y, pt(450f, 740f).x, pt(450f, 740f).y)
                // Wristwatch outline
                path.moveTo(pt(430f, 730f).x, pt(430f, 730f).y)
                path.lineTo(pt(430f, 770f).x, pt(430f, 770f).y)
                path.lineTo(pt(410f, 770f).x, pt(410f, 770f).y)
                path.lineTo(pt(410f, 730f).x, pt(410f, 730f).y)
                path.close()

                // Left Hand holding Coffee Cup
                path.moveTo(pt(410f, 740f).x, pt(410f, 740f).y)
                path.cubicTo(pt(360f, 740f).x, pt(360f, 740f).y, pt(310f, 730f).x, pt(310f, 730f).y, pt(270f, 720f).x, pt(270f, 720f).y)
                // Fingers wrapping cup
                path.moveTo(pt(320f, 750f).x, pt(320f, 750f).y)
                path.lineTo(pt(260f, 750f).x, pt(260f, 750f).y)
                path.moveTo(pt(315f, 780f).x, pt(315f, 780f).y)
                path.lineTo(pt(265f, 780f).x, pt(265f, 780f).y)
                path.moveTo(pt(310f, 810f).x, pt(310f, 810f).y)
                path.lineTo(pt(270f, 810f).x, pt(270f, 810f).y)

                // Iced Coffee Cup with Straw & Lid (Direct from Image 4!)
                // Cup Lid Oval
                path.moveTo(pt(200f, 690f).x, pt(200f, 690f).y)
                path.cubicTo(pt(200f, 675f).x, pt(200f, 675f).y, pt(320f, 675f).x, pt(320f, 675f).y, pt(320f, 690f).x, pt(320f, 690f).y)
                path.cubicTo(pt(320f, 705f).x, pt(320f, 705f).y, pt(200f, 705f).x, pt(200f, 705f).y, pt(200f, 690f).x, pt(200f, 690f).y)
                // Straw
                path.moveTo(pt(260f, 680f).x, pt(260f, 680f).y)
                path.lineTo(pt(240f, 620f).x, pt(240f, 620f).y)
                // Cup Body
                path.moveTo(pt(210f, 700f).x, pt(210f, 700f).y)
                path.lineTo(pt(225f, 830f).x, pt(225f, 830f).y)
                path.cubicTo(pt(225f, 845f).x, pt(225f, 845f).y, pt(295f, 845f).x, pt(295f, 845f).y, pt(295f, 830f).x, pt(295f, 830f).y)
                path.lineTo(pt(310f, 700f).x, pt(310f, 700f).y)

                // Leg & Seated Pants Fold
                path.moveTo(pt(330f, 790f).x, pt(330f, 790f).y)
                path.cubicTo(pt(420f, 830f).x, pt(420f, 830f).y, pt(530f, 840f).x, pt(530f, 840f).y, pt(640f, 840f).x, pt(640f, 840f).y)
                path.moveTo(pt(260f, 850f).x, pt(260f, 850f).y)
                path.cubicTo(pt(350f, 890f).x, pt(350f, 890f).y, pt(450f, 900f).x, pt(450f, 900f).y, pt(560f, 900f).x, pt(560f, 900f).y)
            }

            "pose_midnight_runway" -> {
                // "Midnight Runway ✨" (Walking Stride with Jacket over Shoulder from Image 1)
                // Head tilted downward
                path.moveTo(pt(480f, 260f).x, pt(480f, 260f).y)
                path.cubicTo(pt(430f, 250f).x, pt(430f, 250f).y, pt(400f, 300f).x, pt(400f, 300f).y, pt(420f, 360f).x, pt(420f, 360f).y)
                path.cubicTo(pt(440f, 400f).x, pt(440f, 400f).y, pt(490f, 410f).x, pt(490f, 410f).y, pt(520f, 370f).x, pt(520f, 370f).y)

                // Jacket slung over right shoulder
                path.moveTo(pt(430f, 370f).x, pt(430f, 370f).y)
                path.cubicTo(pt(380f, 380f).x, pt(380f, 380f).y, pt(330f, 410f).x, pt(330f, 410f).y, pt(320f, 480f).x, pt(320f, 480f).y)
                path.cubicTo(pt(300f, 540f).x, pt(300f, 540f).y, pt(340f, 600f).x, pt(340f, 600f).y, pt(380f, 570f).x, pt(380f, 570f).y)
                path.lineTo(pt(420f, 430f).x, pt(420f, 430f).y)

                // White Tee & Torso
                path.moveTo(pt(450f, 390f).x, pt(450f, 390f).y)
                path.lineTo(pt(550f, 400f).x, pt(550f, 400f).y)
                path.cubicTo(pt(570f, 480f).x, pt(570f, 480f).y, pt(550f, 540f).x, pt(550f, 540f).y, pt(530f, 600f).x, pt(530f, 600f).y)
                path.lineTo(pt(440f, 590f).x, pt(440f, 590f).y)
                path.close()

                // Free Left Arm swinging softly beside
                path.moveTo(pt(550f, 410f).x, pt(550f, 410f).y)
                path.cubicTo(pt(580f, 480f).x, pt(580f, 480f).y, pt(610f, 550f).x, pt(610f, 550f).y, pt(630f, 620f).x, pt(630f, 620f).y)

                // Black Trousers & Runway Walking Stride
                // Right Leg stepping forward
                path.moveTo(pt(450f, 590f).x, pt(450f, 590f).y)
                path.cubicTo(pt(480f, 680f).x, pt(480f, 680f).y, pt(530f, 770f).x, pt(530f, 770f).y, pt(570f, 870f).x, pt(570f, 870f).y)
                path.lineTo(pt(530f, 880f).x, pt(530f, 880f).y)
                path.cubicTo(pt(490f, 780f).x, pt(490f, 780f).y, pt(460f, 690f).x, pt(460f, 690f).y, pt(440f, 600f).x, pt(440f, 600f).y)

                // Left Leg trailing back
                path.moveTo(pt(440f, 600f).x, pt(440f, 600f).y)
                path.cubicTo(pt(410f, 680f).x, pt(410f, 680f).y, pt(370f, 760f).x, pt(370f, 760f).y, pt(330f, 830f).x, pt(330f, 830f).y)
                path.lineTo(pt(370f, 840f).x, pt(370f, 840f).y)
                path.cubicTo(pt(410f, 770f).x, pt(410f, 770f).y, pt(450f, 690f).x, pt(450f, 690f).y, pt(480f, 600f).x, pt(480f, 600f).y)
            }

            "pose_city_chill" -> {
                // "City Chill Lean 🎧" (Leaning against pole from Image 1)
                // Pole Line
                path.moveTo(pt(410f, 150f).x, pt(410f, 150f).y)
                path.lineTo(pt(410f, 920f).x, pt(410f, 920f).y)

                // Head with Over-Ear Headphones
                path.moveTo(pt(480f, 320f).x, pt(480f, 320f).y)
                path.cubicTo(pt(450f, 320f).x, pt(450f, 320f).y, pt(440f, 360f).x, pt(440f, 360f).y, pt(450f, 410f).x, pt(450f, 410f).y)
                path.cubicTo(pt(470f, 450f).x, pt(470f, 450f).y, pt(530f, 450f).x, pt(530f, 450f).y, pt(550f, 400f).x, pt(550f, 400f).y)
                // Headphone Band
                path.moveTo(pt(440f, 350f).x, pt(440f, 350f).y)
                path.cubicTo(pt(460f, 300f).x, pt(460f, 300f).y, pt(520f, 300f).x, pt(520f, 300f).y, pt(540f, 350f).x, pt(540f, 350f).y)

                // Leaning Torso & Sleeveless Vest
                path.moveTo(pt(440f, 430f).x, pt(440f, 430f).y)
                path.lineTo(pt(560f, 430f).x, pt(560f, 430f).y)
                path.lineTo(pt(540f, 580f).x, pt(540f, 580f).y)
                path.lineTo(pt(440f, 560f).x, pt(440f, 560f).y)
                path.close()

                // Crossed Legs
                path.moveTo(pt(450f, 570f).x, pt(450f, 570f).y)
                path.lineTo(pt(550f, 860f).x, pt(550f, 860f).y)
                path.moveTo(pt(530f, 580f).x, pt(530f, 580f).y)
                path.lineTo(pt(490f, 860f).x, pt(490f, 860f).y)
            }

            else -> {
                // "Cool Car Lean Pose 🚗" or General Aesthetic Lean
                path.moveTo(pt(480f, 260f).x, pt(480f, 260f).y)
                path.cubicTo(pt(430f, 260f).x, pt(430f, 260f).y, pt(430f, 350f).x, pt(430f, 350f).y, pt(480f, 380f).x, pt(480f, 380f).y)
                path.cubicTo(pt(530f, 380f).x, pt(530f, 380f).y, pt(540f, 310f).x, pt(540f, 310f).y, pt(480f, 260f).x, pt(480f, 260f).y)

                path.moveTo(pt(440f, 390f).x, pt(440f, 390f).y)
                path.lineTo(pt(540f, 390f).x, pt(540f, 390f).y)
                path.lineTo(pt(520f, 580f).x, pt(520f, 580f).y)
                path.lineTo(pt(440f, 570f).x, pt(440f, 570f).y)
                path.close()

                path.moveTo(pt(440f, 570f).x, pt(440f, 570f).y)
                path.lineTo(pt(410f, 880f).x, pt(410f, 880f).y)
                path.moveTo(pt(520f, 580f).x, pt(520f, 580f).y)
                path.lineTo(pt(470f, 880f).x, pt(470f, 880f).y)
            }
        }

        return path
    }

    val BUNDLED_POSES: List<PoseGuide>
        get() = PoseCatalog.menPoses

    val WOMEN_BUNDLED_POSES: List<PoseGuide>
        get() = PoseCatalog.womenPoses

    val GROUP_BUNDLED_POSES: List<PoseGuide>
        get() = PoseCatalog.couplesPoses

    val SQUAD_BUNDLED_POSES: List<PoseGuide>
        get() = PoseCatalog.crewPoses
}
