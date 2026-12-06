package vn.bdbp.chambia.model

enum class TargetType(
    val label: String,
    val shortName: String,
    val realWidthCm: Float,
    val bullseyeX: Float,
    val bullseyeY: Float,
    val description: String
) {
    BIA_4(
        label = "Bia số 4 (Ngực vòng 10–5)",
        shortName = "Bia số 4",
        realWidthCm = 50f,
        bullseyeX = 500f,
        bullseyeY = 580f,
        description = "Bia mục tiêu cố định ban ngày, chấm điểm vòng 10..5 (AK, STV-215, CKC)"
    ),
    BIA_7(
        label = "Bia số 7 (Thân người ẩn hiện)",
        shortName = "Bia số 7",
        realWidthCm = 50f,
        bullseyeX = 500f,
        bullseyeY = 480f,
        description = "Bia thân người ẩn hiện, tính điểm vùng trọng yếu và thân bia"
    ),
    BIA_8(
        label = "Bia số 8 (Người chạy vận động)",
        shortName = "Bia số 8",
        realWidthCm = 50f,
        bullseyeX = 500f,
        bullseyeY = 490f,
        description = "Bia mục tiêu vận động ngang, đánh giá đón đầu và giữ đường ngắm"
    ),
    BIA_K54(
        label = "Bia K54 (Tròn 10 vòng)",
        shortName = "Bia K54",
        realWidthCm = 50f,
        bullseyeX = 500f,
        bullseyeY = 500f,
        description = "Bia tròn đồng tâm 10..1 cho súng ngắn K54 và bài tập ngắm chụm"
    )
}

enum class WeaponType(val label: String) {
    AK_STV("AK-47 / STV-215"),
    K54("Súng ngắn K54"),
    CKC("Súng trường CKC"),
    RPK("Trung liên RPK")
}

enum class ShootingGrade(val label: String) {
    GIOI("GIỎI"),
    KHA("KHÁ"),
    DAT("ĐẠT"),
    KHONG_DAT("KHÔNG ĐẠT")
}

data class BulletHole(
    val id: String,
    val x: Float,
    val y: Float,
    val score: Int
)

data class DiagnosisResult(
    val title: String,
    val directionLabel: String,
    val causes: List<String>,
    val fixes: List<String>,
    val mpiX: Float,
    val mpiY: Float,
    val clusterRadiusWorld: Float,
    val clusterDiameterCm: Float
)

data class SoldierProfile(
    val id: String,
    val fullName: String,
    val unitName: String
)

data class ShootingSession(
    val id: String,
    val soldierId: String,
    val soldierName: String,
    val unitName: String,
    val targetType: TargetType,
    val weaponType: WeaponType,
    val plannedShots: Int,
    val shots: List<BulletHole>,
    val totalScore: Int,
    val maxScore: Int,
    val grade: ShootingGrade,
    val diagnosisTitle: String,
    val clusterDiameterCm: Float,
    val timestampMillis: Long
)

data class OtaReleaseInfo(
    val version: String,
    val buildNumber: Int,
    val apkUrl: String,
    val releaseNotes: String
)

sealed class OtaCheckState {
    data object Idle : OtaCheckState()
    data object Checking : OtaCheckState()
    data class UpToDate(val currentVersion: String) : OtaCheckState()
    data class UpdateAvailable(val release: OtaReleaseInfo) : OtaCheckState()
    data class Downloading(val progressPercent: Int) : OtaCheckState()
    data class ReadyToInstall(val apkPath: String) : OtaCheckState()
    data class Error(val message: String) : OtaCheckState()
}
