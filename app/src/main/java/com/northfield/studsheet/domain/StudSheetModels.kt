package com.northfield.studsheet.domain

import kotlinx.serialization.Serializable

@Serializable
enum class SheetSize(
    val label: String,
    val widthFt: Double,
    val lengthFt: Double,
) {
    SHEET_4X8("4x8", 4.0, 8.0),
    SHEET_4X9("4x9", 4.0, 9.0),
    SHEET_4X10("4x10", 4.0, 10.0),
    SHEET_4X12("4x12", 4.0, 12.0),
    ;

    val areaSqFt: Double
        get() = widthFt * lengthFt
}

@Serializable
enum class HangOrientation(val label: String) {
    AUTO_OPTIMAL("Auto Optimal"),
    HORIZONTAL("Horizontal"),
    VERTICAL("Vertical"),
}

@Serializable
enum class UsgFinishLevel(
    val level: Int,
    val shortLabel: String,
    val summary: String,
    val mudGalPerSqFt: Double,
) {
    LEVEL_1(1, "Level 1", "Fire-tape only (garages & plenums)", 0.025),
    LEVEL_2(2, "Level 2", "Tile / water-resistant substrate", 0.040),
    LEVEL_3(3, "Level 3", "Heavy texture or primer coat", 0.055),
    LEVEL_4(4, "Level 4", "Standard flat / eggshell paint", 0.072),
    LEVEL_5(5, "Level 5", "Full skim coat / critical light", 0.095),
}

@Serializable
enum class TapeType(
    val label: String,
    val rollLengthFt: Int,
) {
    PAPER_250("Paper 250'", 250),
    PAPER_500("Paper 500'", 500),
    FIBERGLASS_MESH("Mesh 300'", 300),
}

@Serializable
enum class CornerBeadStick(
    val lengthFt: Int,
    val label: String,
) {
    BEAD_8FT(8, "8 ft"),
    BEAD_10FT(10, "10 ft"),
    BEAD_12FT(12, "12 ft"),
}

@Serializable
enum class ScrewType(val label: String) {
    COARSE_WOOD("Coarse (Wood)"),
    FINE_STEEL("Fine (Steel)"),
}

@Serializable
enum class FramingMaterial(
    val label: String,
    val isSteel: Boolean,
    val depthLabel: String,
) {
    WOOD_2X4("Wood 2x4 SPF", false, "3-1/2\""),
    WOOD_2X6("Wood 2x6 SPF", false, "5-1/2\""),
    STEEL_358_25GA("Steel 3-5/8\" 25ga", true, "3-5/8\""),
    STEEL_358_20GA("Steel 3-5/8\" 20ga", true, "3-5/8\""),
    STEEL_6_20GA("Steel 6\" 20ga", true, "6\""),
}

@Serializable
enum class StudSpacing(
    val inches: Int,
    val label: String,
) {
    OC_16(16, "16\" O.C."),
    OC_24(24, "24\" O.C."),
}

@Serializable
enum class TopPlateMode(
    val label: String,
    val topPlatePlies: Int,
) {
    DOUBLE_TOP_PLATE("Double Top Plate", 2),
    SINGLE_TOP_PLATE("Single Top Plate", 1),
    STEEL_TOP_TRACK("Steel Top Track", 1),
}

@Serializable
enum class OpeningType(val label: String) {
    DOOR("Door"),
    WINDOW("Window"),
    ARCHWAY("Cased Opening"),
}

@Serializable
data class RoughOpening(
    val id: String,
    val label: String,
    val type: OpeningType,
    val widthFt: Double,
    val heightFt: Double,
    val sillHeightFt: Double = 0.0,
    val offsetFromLeftFt: Double = 2.0,
) {
    val areaSqFt: Double
        get() = widthFt.coerceAtLeast(0.0) * heightFt.coerceAtLeast(0.0)
}

@Serializable
data class RoomSpec(
    val id: String,
    val name: String,
    val lengthFt: Double,
    val widthFt: Double,
    val ceilingHeightFt: Double,
    val includeCeiling: Boolean = true,
    val ceilingSlopeFactor: Double = 1.0,
    val isSingleWallOnly: Boolean = false,
    val outsideCorners: Int = 2,
    val sheetSize: SheetSize = SheetSize.SHEET_4X12,
    val hangOrientation: HangOrientation = HangOrientation.AUTO_OPTIMAL,
    val wastePercent: Double = 10.0,
    val openingDeductionThresholdSqFt: Double = 12.0,
    val deductAllOpenings: Boolean = false,
    val finishLevel: UsgFinishLevel = UsgFinishLevel.LEVEL_4,
    val tapeType: TapeType = TapeType.PAPER_250,
    val cornerBeadStick: CornerBeadStick = CornerBeadStick.BEAD_8FT,
    val screwType: ScrewType = ScrewType.COARSE_WOOD,
    val framingMaterial: FramingMaterial = FramingMaterial.WOOD_2X4,
    val studSpacing: StudSpacing = StudSpacing.OC_16,
    val topPlateMode: TopPlateMode = TopPlateMode.DOUBLE_TOP_PLATE,
    val openings: List<RoughOpening> = emptyList(),
)

@Serializable
data class MaterialPriceBook(
    val id: String = "default",
    val name: String = "Standard Supply House",
    val pricePerSheet: Double = 16.50,
    val pricePerMudBucket45Gal: Double = 21.00,
    val pricePerTapeRoll: Double = 6.25,
    val pricePerCornerBeadStick: Double = 5.50,
    val pricePerScrewBox5Lb: Double = 28.00,
    val pricePerWoodStud: Double = 4.25,
    val pricePerSteelStud: Double = 7.40,
    val pricePerPlateOrTrackStick10Ft: Double = 8.90,
    val pricePerHeaderLf: Double = 4.10,
)

@Serializable
data class OrientationComparison(
    val horizontalSheets: Int,
    val verticalSheets: Int,
    val horizontalWasteSqFt: Double,
    val verticalWasteSqFt: Double,
    val recommended: HangOrientation,
    val buttJointReductionNote: String,
)

@Serializable
data class DrywallResult(
    val wallLinearFt: Double,
    val wallGrossSqFt: Double,
    val ceilingSqFt: Double,
    val deductedOpeningSqFt: Double,
    val netBoardSqFt: Double,
    val rawSheets: Int,
    val wasteAllowanceSheets: Int,
    val totalSheets: Int,
    val wallSheets: Int,
    val ceilingSheets: Int,
    val effectiveOrientation: HangOrientation,
    val comparison: OrientationComparison,
)

@Serializable
data class FinishMaterialResult(
    val finishLevel: UsgFinishLevel,
    val mudGallons: Double,
    val buckets45Gal: Int,
    val tapeLinearFt: Double,
    val tapeRolls: Int,
    val cornerBeadLinearFt: Double,
    val cornerBeadSticks: Int,
    val screwCount: Int,
    val screwBoxes5Lb: Int,
)

@Serializable
data class FramingResult(
    val material: FramingMaterial,
    val spacing: StudSpacing,
    val commonStuds: Int,
    val kingStuds: Int,
    val jackStuds: Int,
    val crippleStuds: Int,
    val totalStuds: Int,
    val bottomPlateOrTrackLf: Double,
    val topPlateOrTrackLf: Double,
    val plateOrTrackSticks10Ft: Int,
    val headerLinearFt: Double,
)

@Serializable
data class CostBreakdown(
    val drywallCost: Double,
    val finishCost: Double,
    val framingCost: Double,
) {
    val totalCost: Double
        get() = drywallCost + finishCost + framingCost
}

@Serializable
data class RoomTakeoffResult(
    val room: RoomSpec,
    val drywall: DrywallResult,
    val finish: FinishMaterialResult,
    val framing: FramingResult,
    val cost: CostBreakdown,
)

@Serializable
data class JobTakeoffSummary(
    val jobId: String,
    val jobName: String,
    val clientName: String,
    val roomResults: List<RoomTakeoffResult>,
    val totalSheets: Int,
    val totalNetSqFt: Double,
    val totalMudGallons: Double,
    val totalMudBuckets45Gal: Int,
    val totalTapeRolls: Int,
    val totalCornerBeadSticks: Int,
    val totalScrews: Int,
    val totalScrewBoxes5Lb: Int,
    val totalStuds: Int,
    val totalPlateSticks10Ft: Int,
    val totalHeaderLf: Double,
    val totalCost: CostBreakdown,
)
