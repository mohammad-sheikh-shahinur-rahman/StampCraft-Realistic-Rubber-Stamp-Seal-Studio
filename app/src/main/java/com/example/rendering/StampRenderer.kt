package com.example.rendering

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Typeface
import com.example.model.PaperType
import com.example.model.StampConfig
import com.example.model.StampEmblem
import com.example.model.StampShape
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

object StampRenderer {

    fun renderStampBitmap(context: Context, config: StampConfig, width: Int = 1200, height: Int = 1200): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val random = Random(config.randomSeed)

        // 1. Draw Paper Background
        drawPaperBackground(canvas, width, height, config.paperType, random)

        // 2. Render Stamp Impression
        val stampBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val stampCanvas = Canvas(stampBitmap)
        
        drawStampImpression(stampCanvas, width, height, config, random)

        // 3. Apply Realistic Ink Absorption & Edge Bleed (if not clean preview)
        val processedStamp = if (config.isCleanPreview) {
            stampBitmap
        } else {
            applyInkBleedAndTexture(stampBitmap, config, random)
        }

        // 4. Draw Processed Stamp Onto Paper with Multiply / Alpha Blend
        val paint = Paint().apply {
            isAntiAlias = true
            isFilterBitmap = true
            alpha = (config.inkOpacity * 255).toInt()
        }
        
        canvas.drawBitmap(processedStamp, 0f, 0f, paint)

        // 5. Draw Digital Stamp Sample Disclaimer Banner
        drawDisclaimerOverlay(canvas, width, height)

        return bitmap
    }

    fun renderStampOnlyBitmap(context: Context, config: StampConfig, width: Int = 1200, height: Int = 1200): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap) // Transparent background
        val random = Random(config.randomSeed)

        val stampBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val stampCanvas = Canvas(stampBitmap)
        
        drawStampImpression(stampCanvas, width, height, config, random)

        val processedStamp = if (config.isCleanPreview) {
            stampBitmap
        } else {
            applyInkBleedAndTexture(stampBitmap, config, random)
        }

        val paint = Paint().apply {
            isAntiAlias = true
            isFilterBitmap = true
            alpha = (config.inkOpacity * 255).toInt()
        }
        
        canvas.drawBitmap(processedStamp, 0f, 0f, paint)
        return bitmap
    }

    private fun drawPaperBackground(canvas: Canvas, width: Int, height: Int, paperType: PaperType, random: Random) {
        val paint = Paint().apply { isAntiAlias = true }
        
        val baseColor = when (paperType) {
            PaperType.WHITE_OFFICE -> Color.rgb(250, 250, 252)
            PaperType.A4_DOCUMENT -> Color.rgb(245, 246, 248)
            PaperType.CREAM_PAPER -> Color.rgb(247, 243, 233)
            PaperType.RECYCLED_PAPER -> Color.rgb(235, 227, 213)
            PaperType.TEXTURED_PAPER -> Color.rgb(242, 237, 225)
            PaperType.CUSTOM -> Color.rgb(245, 243, 238)
        }
        canvas.drawColor(baseColor)

        // Draw subtle paper grain and fibers
        paint.strokeWidth = 1f
        val grainCount = (width * height / 1200).coerceIn(400, 1500)
        for (i in 0 until grainCount) {
            val x = random.nextFloat() * width
            val y = random.nextFloat() * height
            val len = random.nextFloat() * 4f + 1f
            val angle = random.nextFloat() * 360f
            
            val grainColor = if (paperType == PaperType.RECYCLED_PAPER || paperType == PaperType.TEXTURED_PAPER) {
                Color.argb(random.nextInt(15, 45), random.nextInt(80, 140), random.nextInt(70, 130), random.nextInt(50, 110))
            } else {
                Color.argb(random.nextInt(8, 25), 180, 175, 160)
            }
            paint.color = grainColor
            
            canvas.save()
            canvas.rotate(angle, x, y)
            canvas.drawLine(x, y, x + len, y, paint)
            canvas.restore()
        }

        val vignettePaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 40f
            color = Color.argb(12, 0, 0, 0)
        }
        canvas.drawRect(20f, 20f, width - 20f, height - 20f, vignettePaint)
    }

    private fun drawStampImpression(canvas: Canvas, width: Int, height: Int, config: StampConfig, random: Random) {
        val cx = width / 2f
        val cy = height / 2f
        val baseRadius = (width.coerceAtMost(height) / 2.8f) * config.stampSize

        canvas.save()
        canvas.rotate(config.rotation, cx, cy)

        val inkColorInt = config.inkColor.colorValue.toInt()
        val stampPaint = Paint().apply {
            isAntiAlias = true
            color = inkColorInt
            style = Paint.Style.STROKE
            strokeWidth = config.borderThickness
        }

        val fillPaint = Paint().apply {
            isAntiAlias = true
            color = inkColorInt
            style = Paint.Style.FILL
        }

        val textPaint = Paint().apply {
            isAntiAlias = true
            color = inkColorInt
            textSize = 32f
            textAlign = Paint.Align.CENTER
            typeface = when (config.fontStyle) {
                com.example.model.FontStyle.CLASSIC_SERIF -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
                com.example.model.FontStyle.MODERN_SANS -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                com.example.model.FontStyle.BOLD_BLOCK -> Typeface.DEFAULT_BOLD
                com.example.model.FontStyle.ELEGANT_SCRIPT -> Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            }
        }

        val alphaDensity = (config.inkDensity * 255).toInt().coerceIn(50, 255)
        stampPaint.alpha = alphaDensity
        fillPaint.alpha = alphaDensity
        textPaint.alpha = alphaDensity

        when (config.shape) {
            StampShape.CIRCULAR, StampShape.COMPANY_SEAL -> {
                canvas.drawCircle(cx, cy, baseRadius, stampPaint)
                stampPaint.strokeWidth = config.borderThickness * 0.6f
                canvas.drawCircle(cx, cy, baseRadius - 18f, stampPaint)

                if (config.shape == StampShape.COMPANY_SEAL) {
                    val dashPaint = Paint(stampPaint).apply {
                        strokeWidth = 3f
                        pathEffect = DashPathEffect(floatArrayOf(12f, 8f), 0f)
                    }
                    canvas.drawCircle(cx, cy, baseRadius - 36f, dashPaint)
                }

                drawCircularText(canvas, config.textTop, cx, cy, baseRadius - 28f, true, textPaint)
                drawCircularText(canvas, config.textBottom, cx, cy, baseRadius - 28f, false, textPaint)
                drawCenterContent(canvas, cx, cy, baseRadius * 0.55f, config, fillPaint, textPaint)
            }
            StampShape.SERRATED_SEAL -> {
                drawSerratedBorder(canvas, cx, cy, baseRadius, stampPaint)
                canvas.drawCircle(cx, cy, baseRadius - 24f, stampPaint)

                drawCircularText(canvas, config.textTop, cx, cy, baseRadius - 36f, true, textPaint)
                drawCircularText(canvas, config.textBottom, cx, cy, baseRadius - 36f, false, textPaint)

                textPaint.textSize = 30f
                canvas.drawText(config.textCenter, cx, cy - 10f, textPaint)
                if (config.subText.isNotEmpty()) {
                    textPaint.textSize = 22f
                    canvas.drawText(config.subText, cx, cy + 30f, textPaint)
                }
            }
            StampShape.RECTANGULAR -> {
                val rectWidth = baseRadius * 1.9f
                val rectHeight = baseRadius * 1.2f
                val rect = RectF(cx - rectWidth / 2f, cy - rectHeight / 2f, cx + rectWidth / 2f, cy + rectHeight / 2f)
                
                stampPaint.strokeWidth = config.borderThickness
                canvas.drawRoundRect(rect, 20f, 20f, stampPaint)

                val innerRect = RectF(rect.left + 10f, rect.top + 10f, rect.right - 10f, rect.bottom - 10f)
                stampPaint.strokeWidth = config.borderThickness * 0.5f
                canvas.drawRoundRect(innerRect, 14f, 14f, stampPaint)

                textPaint.textSize = 36f
                canvas.drawText(config.textCenter, cx, cy - 5f, textPaint)
                textPaint.textSize = 26f
                if (config.textTop.isNotEmpty()) {
                    canvas.drawText(config.textTop, cx, cy - rectHeight / 2f + 38f, textPaint)
                }
                if (config.textBottom.isNotEmpty()) {
                    canvas.drawText(config.textBottom, cx, cy + rectHeight / 2f - 32f, textPaint)
                }
                if (config.subText.isNotEmpty()) {
                    textPaint.textSize = 22f
                    canvas.drawText(config.subText, cx, cy + 38f, textPaint)
                }
            }
            StampShape.OVAL -> {
                val ovalWidth = baseRadius * 1.7f
                val ovalHeight = baseRadius * 1.0f
                val ovalRect = RectF(cx - ovalWidth / 2f, cy - ovalHeight / 2f, cx + ovalWidth / 2f, cy + ovalHeight / 2f)
                
                stampPaint.strokeWidth = config.borderThickness
                canvas.drawOval(ovalRect, stampPaint)
                
                val innerOval = RectF(ovalRect.left + 14f, ovalRect.top + 14f, ovalRect.right - 14f, ovalRect.bottom - 14f)
                stampPaint.strokeWidth = config.borderThickness * 0.5f
                canvas.drawOval(innerOval, stampPaint)

                textPaint.textSize = 36f
                canvas.drawText(config.textCenter, cx, cy + 10f, textPaint)
                textPaint.textSize = 22f
                if (config.textTop.isNotEmpty()) {
                    canvas.drawText(config.textTop, cx, cy - 35f, textPaint)
                }
                if (config.textBottom.isNotEmpty()) {
                    canvas.drawText(config.textBottom, cx, cy + 55f, textPaint)
                }
            }
            StampShape.PERSONAL_SEAL -> {
                canvas.drawCircle(cx, cy, baseRadius, stampPaint)
                stampPaint.strokeWidth = 2f
                canvas.drawCircle(cx, cy, baseRadius - 8f, stampPaint)

                drawCircularText(canvas, config.textTop, cx, cy, baseRadius - 22f, true, textPaint)
                drawCircularText(canvas, config.textBottom, cx, cy, baseRadius - 22f, false, textPaint)

                textPaint.textSize = 48f
                textPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
                canvas.drawText(config.textCenter, cx, cy + 12f, textPaint)
            }
        }

        canvas.restore()
    }

    private fun drawSerratedBorder(canvas: Canvas, cx: Float, cy: Float, radius: Float, paint: Paint) {
        val path = Path()
        val teeth = 48
        val angleStep = (2 * Math.PI / teeth).toFloat()
        val outerR = radius
        val innerR = radius - 14f

        for (i in 0 until teeth) {
            val a1 = i * angleStep
            val a2 = (i + 0.5f) * angleStep
            val x1 = cx + (outerR * cos(a1.toDouble())).toFloat()
            val y1 = cy + (outerR * sin(a1.toDouble())).toFloat()
            val x2 = cx + (innerR * cos(a2.toDouble())).toFloat()
            val y2 = cy + (innerR * sin(a2.toDouble())).toFloat()

            if (i == 0) path.moveTo(x1, y1) else path.lineTo(x1, y1)
            path.lineTo(x2, y2)
        }
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawCircularText(canvas: Canvas, text: String, cx: Float, cy: Float, radius: Float, isTop: Boolean, paint: Paint) {
        if (text.isEmpty()) return
        val path = Path()
        val rect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
        
        if (isTop) {
            path.addArc(rect, -180f, 180f)
            canvas.drawTextOnPath(text, path, 0f, 10f, paint)
        } else {
            path.addArc(rect, 0f, 180f)
            canvas.drawTextOnPath(text, path, 0f, -5f, paint)
        }
    }

    private fun drawCenterContent(canvas: Canvas, cx: Float, cy: Float, radius: Float, config: StampConfig, fillPaint: Paint, textPaint: Paint) {
        when (config.emblem) {
            StampEmblem.STAR -> drawStar(canvas, cx, cy - 25f, 32f, fillPaint)
            StampEmblem.CROWN -> drawCrown(canvas, cx, cy - 30f, 50f, fillPaint)
            StampEmblem.SHIELD -> drawShield(canvas, cx, cy - 30f, 40f, fillPaint)
            else -> {}
        }

        textPaint.textSize = 38f
        textPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        canvas.drawText(config.textCenter, cx, cy + 20f, textPaint)

        if (config.subText.isNotEmpty()) {
            textPaint.textSize = 20f
            textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            canvas.drawText(config.subText, cx, cy + 55f, textPaint)
        }
    }

    private fun drawStar(canvas: Canvas, x: Float, y: Float, radius: Float, paint: Paint) {
        val path = Path()
        val pts = 5
        val ang = Math.PI / pts
        for (i in 0 until (2 * pts)) {
            val r = if (i % 2 == 0) radius else radius / 2f
            val a = i * ang - Math.PI / 2
            val px = x + (r * cos(a)).toFloat()
            val py = y + (r * sin(a)).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawCrown(canvas: Canvas, x: Float, y: Float, size: Float, paint: Paint) {
        val path = Path().apply {
            moveTo(x - size / 2f, y + size / 3f)
            lineTo(x + size / 2f, y + size / 3f)
            lineTo(x + size / 2.5f, y - size / 3f)
            lineTo(x + size / 6f, y)
            lineTo(x, y - size / 2f)
            lineTo(x - size / 6f, y)
            lineTo(x - size / 2.5f, y - size / 3f)
            close()
        }
        canvas.drawPath(path, paint)
    }

    private fun drawShield(canvas: Canvas, x: Float, y: Float, size: Float, paint: Paint) {
        val path = Path().apply {
            moveTo(x - size / 2f, y - size / 2f)
            lineTo(x + size / 2f, y - size / 2f)
            lineTo(x + size / 2f, y)
            quadTo(x + size / 2f, y + size / 2f, x, y + size / 1.2f)
            quadTo(x - size / 2f, y + size / 2f, x - size / 2f, y)
            close()
        }
        canvas.drawPath(path, paint)
    }

    private fun applyInkBleedAndTexture(bitmap: Bitmap, config: StampConfig, random: Random): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint().apply { isAntiAlias = true }

        val p = Paint().apply {
            isAntiAlias = true
            alpha = (255 * config.inkBleeding).toInt()
        }

        canvas.save()
        canvas.translate(1.5f * config.inkBleeding, 1.5f * config.inkBleeding)
        canvas.drawBitmap(bitmap, 0f, 0f, p)
        canvas.restore()

        canvas.drawBitmap(bitmap, 0f, 0f, paint)

        val specklePaint = Paint().apply {
            isAntiAlias = true
            color = Color.TRANSPARENT
            xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        }

        val blotchCount = (width * height / 4000 * config.edgeRoughness).toInt().coerceIn(10, 80)
        for (i in 0 until blotchCount) {
            val sx = random.nextFloat() * width
            val sy = random.nextFloat() * height
            val sRadius = random.nextFloat() * 6f + 2f
            specklePaint.alpha = random.nextInt(40, 120)
            canvas.drawCircle(sx, sy, sRadius, specklePaint)
        }

        return output
    }

    private fun drawDisclaimerOverlay(canvas: Canvas, width: Int, height: Int) {
        val paint = Paint().apply {
            isAntiAlias = true
            color = Color.argb(130, 100, 100, 100)
            textSize = 22f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("DIGITAL STAMP SAMPLE — FOR CREATIVE & DECORATIVE USE ONLY", width / 2f, height - 30f, paint)
    }
}
