package vn.bdbp.chambia.engine

import vn.bdbp.chambia.data.AppConfig
import vn.bdbp.chambia.model.BulletHole
import vn.bdbp.chambia.model.DiagnosisResult
import vn.bdbp.chambia.model.ShootingGrade
import vn.bdbp.chambia.model.TargetType
import kotlin.math.atan2
import kotlin.math.hypot

object ShootingAnalyzer {

    fun scoreShot(targetType: TargetType, x: Float, y: Float): Int {
        val dx = x - targetType.bullseyeX
        val dy = y - targetType.bullseyeY
        val r = hypot(dx, dy)

        return when (targetType) {
            TargetType.BIA_4 -> {
                when {
                    r <= 72f -> 10
                    r <= 140f -> 9
                    r <= 210f -> 8
                    r <= 280f -> 7
                    r <= 350f -> 6
                    isInsideBia4Silhouette(x, y) -> 5
                    else -> 0
                }
            }
            TargetType.BIA_K54 -> {
                val ringWidth = 43f
                val ring = 10 - (r / ringWidth).toInt()
                if (r <= ringWidth * 10f) ring.coerceIn(1, 10) else 0
            }
            TargetType.BIA_7 -> {
                if (!isInsideBia7Silhouette(x, y)) 0
                else when {
                    r <= 80f -> 10
                    r <= 165f -> 9
                    r <= 260f -> 8
                    else -> 7
                }
            }
            TargetType.BIA_8 -> {
                if (!isInsideBia8Silhouette(x, y)) 0
                else when {
                    r <= 85f -> 10
                    r <= 175f -> 9
                    r <= 270f -> 8
                    else -> 7
                }
            }
        }
    }

    fun isInsideBia4Silhouette(x: Float, y: Float): Boolean {
        // Head box
        val inHead = x in 410f..590f && y in 110f..290f
        // Shoulders & chest torso
        val inTorso = x in 140f..860f && y in 290f..930f
        return inHead || inTorso
    }

    fun isInsideBia7Silhouette(x: Float, y: Float): Boolean {
        val inHead = x in 430f..570f && y in 70f..210f
        val inUpper = x in 260f..740f && y in 210f..620f
        val inLower = x in 320f..680f && y in 620f..950f
        return inHead || inUpper || inLower
    }

    fun isInsideBia8Silhouette(x: Float, y: Float): Boolean {
        val inHead = x in 435f..575f && y in 85f..215f
        val inBody = x in 275f..735f && y in 215f..660f
        val inLegs = x in 305f..710f && y in 660f..945f
        return inHead || inBody || inLegs
    }

    fun evaluateGrade(totalScore: Int, plannedShots: Int): ShootingGrade {
        val maxScore = (plannedShots.coerceAtLeast(1) * 10).toFloat()
        val ratio = totalScore / maxScore
        return when {
            ratio >= 0.83f -> ShootingGrade.GIOI
            ratio >= 0.66f -> ShootingGrade.KHA
            ratio >= 0.50f -> ShootingGrade.DAT
            else -> ShootingGrade.KHONG_DAT
        }
    }

    fun analyzeClusterAndDiagnose(
        targetType: TargetType,
        shots: List<BulletHole>
    ): DiagnosisResult? {
        if (shots.isEmpty()) return null

        val mpiX = shots.map { it.x }.average().toFloat()
        val mpiY = shots.map { it.y }.average().toFloat()

        val maxRadiusWorld = if (shots.size == 1) {
            18f
        } else {
            shots.maxOf { hypot(it.x - mpiX, it.y - mpiY) }.coerceAtLeast(18f)
        }

        val cmPerWorldUnit = targetType.realWidthCm / AppConfig.CANVAS_SIZE
        val diameterCm = maxRadiusWorld * 2f * cmPerWorldUnit

        val dx = mpiX - targetType.bullseyeX
        val dy = mpiY - targetType.bullseyeY
        val offsetDist = hypot(dx, dy)
        val offsetCm = offsetDist * cmPerWorldUnit

        val isScattered = shots.size >= 3 && diameterCm >= 22f
        val isCentered = offsetDist <= 75f

        if (isCentered && !isScattered) {
            return DiagnosisResult(
                title = "Kỹ thuật ổn định — Đạt chuẩn tâm bia",
                directionLabel = "Tâm chùm đạn chuẩn (lệch ${"%.1f".format(offsetCm)} cm)",
                causes = listOf("Đường ngắm cơ bản, tư thế tỳ vai và nhịp bóp cò đều tốt."),
                fixes = listOf("Tiếp tục duy trì nhịp thở êm, tăng cự ly hoặc rút ngắn thời gian lấy đường ngắm."),
                mpiX = mpiX,
                mpiY = mpiY,
                clusterRadiusWorld = maxRadiusWorld,
                clusterDiameterCm = diameterCm
            )
        }

        if (isScattered) {
            return DiagnosisResult(
                title = "Chùm đạn tản mát rộng (${"%.1f".format(diameterCm)} cm)",
                directionLabel = "Tản mát đa hướng",
                causes = listOf(
                    "Tư thế tỳ vai / kẹp má chưa thống nhất giữa các phát bắn.",
                    "Nhịp nín thở không đều hoặc mắt điều tiết thay đổi giữa đầu ruồi và bia.",
                    "Bóp cò giật cục, chưa giữ nguyên đường ngắm sau khi đạn nổ."
                ),
                fixes = listOf(
                    "Kiểm tra lại điểm tỳ báng súng vào hõm vai và độ thả lỏng cơ thể.",
                    "Tập trung nhìn rõ đỉnh đầu ruồi (bia mờ nhẹ), nín thở tự nhiên ở cuối nhịp thở ra.",
                    "Tập bóp cò êm, tăng lực từ từ theo trục nòng súng và giữ ngắm thêm 1 giây sau khi nổ."
                ),
                mpiX = mpiX,
                mpiY = mpiY,
                clusterRadiusWorld = maxRadiusWorld,
                clusterDiameterCm = diameterCm
            )
        }

        // Chùm đạn tương đối chụm nhưng bị lệch hướng
        val angleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble()))
        // Note: y increases downward! (-90 is Top/12h, 0 is Right/3h, 90 is Bottom/6h, +-180 is Left/9h)
        return when {
            angleDeg in 112.5..157.5 -> DiagnosisResult(
                title = "Chùm đạn lệch THẤP - TRÁI (hướng 7–8 giờ)",
                directionLabel = "Lệch Thấp - Trái (${"%.1f".format(offsetCm)} cm)",
                causes = listOf(
                    "Giật cò đột ngột hoặc dùng đốt ngón tay trỏ bóp cò quá sâu kéo mũi súng xuống trái.",
                    "Gồng cổ tay phải hoặc phản xạ chớp mắt/nhấn vai chờ tiếng nổ."
                ),
                fixes = listOf(
                    "Đặt phần đệm đốt 1 ngón trỏ vào mặt cò, kéo thẳng về sau dọc trục nòng.",
                    "Thực hành bắn khan (không đạn) đặt vỏ đạn trên đầu nòng để rèn phản xạ êm tay."
                ),
                mpiX = mpiX,
                mpiY = mpiY,
                clusterRadiusWorld = maxRadiusWorld,
                clusterDiameterCm = diameterCm
            )
            angleDeg in 22.5..67.5 -> DiagnosisResult(
                title = "Chùm đạn lệch THẤP - PHẢI (hướng 4–5 giờ)",
                directionLabel = "Lệch Thấp - Phải (${"%.1f".format(offsetCm)} cm)",
                causes = listOf(
                    "Áp má / đè cằm quá mạnh lên báng súng hoặc ghì tay nắm quá chặt.",
                    "Thả lỏng vai tỳ súng đúng thời điểm bóp cò."
                ),
                fixes = listOf(
                    "Giữ lực áp má vừa phải, ổn định trước khi bóp cò.",
                    "Siết đều các ngón tay nắm vừa đủ chắc, tránh bóp cả bàn tay lúc điểm hỏa."
                ),
                mpiX = mpiX,
                mpiY = mpiY,
                clusterRadiusWorld = maxRadiusWorld,
                clusterDiameterCm = diameterCm
            )
            angleDeg in 67.5..112.5 -> DiagnosisResult(
                title = "Chùm đạn lệch THẤP (hướng 6 giờ)",
                directionLabel = "Lệch Thấp (${"%.1f".format(offsetCm)} cm)",
                causes = listOf(
                    "Đầu ruồi thấp hơn mép trên khe ngắm (đường ngắm non).",
                    "Nhấn mũi súng xuống hoặc cúi đầu theo mục tiêu khi bóp cò."
                ),
                fixes = listOf(
                    "Căn đỉnh đầu ruồi bằng ngang với mặt trên khe ngắm.",
                    "Giữ nguyên tư thế đầu và cổ sau khi phát súng nổ."
                ),
                mpiX = mpiX,
                mpiY = mpiY,
                clusterRadiusWorld = maxRadiusWorld,
                clusterDiameterCm = diameterCm
            )
            angleDeg in -112.5..-67.5 -> DiagnosisResult(
                title = "Chùm đạn lệch CAO (hướng 12 giờ)",
                directionLabel = "Lệch Cao (${"%.1f".format(offsetCm)} cm)",
                causes = listOf(
                    "Đầu ruồi nhô cao hơn khe ngắm (đường ngắm thô).",
                    "Nín thở quá lâu gây thiếu oxy làm cơ run nâng đầu nòng lên.",
                    "Bệ tỳ súng quá cứng khiến nòng nảy cao."
                ),
                fixes = listOf(
                    "Hạ đỉnh đầu ruồi bằng đúng mặt trên khe ngắm, nhìn chính giữa khe sáng hai bên.",
                    "Nếu ngắm quá 6–8 giây chưa bắn được thì hạ súng thở đều rồi lấy lại đường ngắm."
                ),
                mpiX = mpiX,
                mpiY = mpiY,
                clusterRadiusWorld = maxRadiusWorld,
                clusterDiameterCm = diameterCm
            )
            angleDeg in -157.5..-112.5 -> DiagnosisResult(
                title = "Chùm đạn lệch CAO - TRÁI (hướng 10–11 giờ)",
                directionLabel = "Lệch Cao - Trái (${"%.1f".format(offsetCm)} cm)",
                causes = listOf(
                    "Đầu ruồi lệch trái trong khe ngắm kết hợp ngắm thô.",
                    "Đẩy vai hoặc nghiêng mặt súng sang trái."
                ),
                fixes = listOf(
                    "Giữ mặt súng thăng bằng không nghiêng, chia đều khe sáng hai bên đầu ruồi."
                ),
                mpiX = mpiX,
                mpiY = mpiY,
                clusterRadiusWorld = maxRadiusWorld,
                clusterDiameterCm = diameterCm
            )
            angleDeg in -67.5..-22.5 -> DiagnosisResult(
                title = "Chùm đạn lệch CAO - PHẢI (hướng 1–2 giờ)",
                directionLabel = "Lệch Cao - Phải (${"%.1f".format(offsetCm)} cm)",
                causes = listOf(
                    "Ngắm thô (đầu ruồi cao) kết hợp dùng đầu ngón tay đẩy ngang cò sang phải.",
                    "Gồng bả vai phải khi điểm hỏa."
                ),
                fixes = listOf(
                    "Thả lỏng vai phải, đặt cò đúng vị trí và căn lại đỉnh đầu ruồi."
                ),
                mpiX = mpiX,
                mpiY = mpiY,
                clusterRadiusWorld = maxRadiusWorld,
                clusterDiameterCm = diameterCm
            )
            angleDeg in -22.5..22.5 -> DiagnosisResult(
                title = "Chùm đạn chụm nhưng lệch PHẢI (hướng 3 giờ)",
                directionLabel = "Lệch Phải (${"%.1f".format(offsetCm)} cm)",
                causes = listOf(
                    "Lấy khe sáng bên trái đầu ruồi rộng hơn bên phải (đầu ruồi lệch phải).",
                    "Hoặc súng bị lệch thước ngắm/đầu ruồi sang trái, hoặc gió tạt từ trái sang."
                ),
                fixes = listOf(
                    "Căn đều khe sáng hai bên đầu ruồi; nếu ngắm chuẩn vẫn lệch đều thì kiểm tra hiệu chỉnh đầu ruồi."
                ),
                mpiX = mpiX,
                mpiY = mpiY,
                clusterRadiusWorld = maxRadiusWorld,
                clusterDiameterCm = diameterCm
            )
            else -> DiagnosisResult(
                title = "Chùm đạn chụm nhưng lệch TRÁI (hướng 9 giờ)",
                directionLabel = "Lệch Trái (${"%.1f".format(offsetCm)} cm)",
                causes = listOf(
                    "Đầu ruồi áp sát cạnh trái khe ngắm, hoặc bóp cò kéo ngang sang trái.",
                    "Hoặc gió tạt từ phải sang / cần hiệu chỉnh đầu ruồi."
                ),
                fixes = listOf(
                    "Chia đều khe sáng hai bên đầu ruồi và kéo cò thẳng trục nòng."
                ),
                mpiX = mpiX,
                mpiY = mpiY,
                clusterRadiusWorld = maxRadiusWorld,
                clusterDiameterCm = diameterCm
            )
        }
    }
}
