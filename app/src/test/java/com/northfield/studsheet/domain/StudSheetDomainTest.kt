package com.northfield.studsheet.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudSheetDomainTest {

    @Test
    fun drywallCalculator_computesStandardRoomWithCeilingAndDeductions() {
        val room = RoomSpec(
            id = "r1",
            name = "Living Room",
            lengthFt = 16.0,
            widthFt = 12.0,
            ceilingHeightFt = 8.0,
            includeCeiling = true,
            sheetSize = SheetSize.SHEET_4X12,
            hangOrientation = HangOrientation.HORIZONTAL,
            wastePercent = 10.0,
            openingDeductionThresholdSqFt = 12.0,
            deductAllOpenings = false,
            openings = listOf(
                RoughOpening("d1", "Entry Door", OpeningType.DOOR, 3.0, 6.67),
                RoughOpening("w1", "Small Vent", OpeningType.WINDOW, 2.0, 2.0),
            ),
        )

        val result = DrywallCalculator.calculate(room)
        // Perimeter = 2*(16+12)=56ft; Wall gross = 56*8 = 448; Ceiling = 192
        // Door = 20.01 >= 12 (deducted); Vent = 4.0 < 12 (not deducted)
        assertEquals(56.0, result.wallLinearFt, 0.01)
        assertEquals(448.0, result.wallGrossSqFt, 0.01)
        assertEquals(192.0, result.ceilingSqFt, 0.01)
        assertEquals(20.01, result.deductedOpeningSqFt, 0.05)
        assertEquals(619.99, result.netBoardSqFt, 0.05)
        assertTrue(result.totalSheets >= result.rawSheets)
    }

    @Test
    fun drywallCalculator_singlePartitionWallIgnoresWidthAndCeiling() {
        val partition = RoomSpec(
            id = "p1",
            name = "Partition",
            lengthFt = 14.0,
            widthFt = 12.0,
            ceilingHeightFt = 9.0,
            includeCeiling = true,
            isSingleWallOnly = true,
        )

        val result = DrywallCalculator.calculate(partition)
        assertEquals(14.0, result.wallLinearFt, 0.01)
        assertEquals(0.0, result.ceilingSqFt, 0.01)
        assertEquals(126.0, result.wallGrossSqFt, 0.01)
    }

    @Test
    fun finishCalculator_usgLevelsIncreaseMonotonically() {
        val base = RoomSpec(
            id = "r2",
            name = "Suite",
            lengthFt = 15.0,
            widthFt = 12.0,
            ceilingHeightFt = 9.0,
        )
        val drywall = DrywallCalculator.calculate(base)
        val mudByLevel = UsgFinishLevel.entries.map { level ->
            FinishMaterialCalculator.calculate(base.copy(finishLevel = level), drywall).mudGallons
        }
        for (i in 1 until mudByLevel.size) {
            assertTrue(
                "Expected Level ${i + 1} mud > Level $i mud",
                mudByLevel[i] > mudByLevel[i - 1],
            )
        }
        val level4 = FinishMaterialCalculator.calculate(base, drywall)
        assertTrue(level4.screwCount > 500)
        assertTrue(level4.buckets45Gal >= 1)
        assertTrue(level4.tapeRolls >= 1)
    }

    @Test
    fun framingCalculator_countsKingJackCrippleAndPlatesAccurately() {
        val room = RoomSpec(
            id = "f1",
            name = "Framed Wall",
            lengthFt = 20.0,
            widthFt = 0.0,
            ceilingHeightFt = 9.0,
            isSingleWallOnly = true,
            framingMaterial = FramingMaterial.WOOD_2X4,
            studSpacing = StudSpacing.OC_16,
            topPlateMode = TopPlateMode.DOUBLE_TOP_PLATE,
            openings = listOf(
                RoughOpening("d1", "Door", OpeningType.DOOR, 3.0, 6.67),
                RoughOpening("w1", "Wide Window", OpeningType.WINDOW, 6.0, 4.0, sillHeightFt = 3.0),
            ),
        )

        val framing = FramingCalculator.calculate(room, 20.0)
        // 2 openings -> 4 king studs; door (2 jacks) + 6ft window (4 jacks) = 6 jacks
        assertEquals(4, framing.kingStuds)
        assertEquals(6, framing.jackStuds)
        assertTrue(framing.crippleStuds > 0)
        assertEquals(20.0, framing.bottomPlateOrTrackLf, 0.01)
        assertEquals(40.0, framing.topPlateOrTrackLf, 0.01)
        assertEquals(6, framing.plateOrTrackSticks10Ft)
        assertTrue(framing.headerLinearFt >= 19.0)
    }

    @Test
    fun csvSanitizer_neutralizesFormulaInjectionWithoutDoubleQuoting() {
        assertEquals("'=CMD()", TakeoffSanitizerAndExport.sanitizeCsvCell("=CMD()"))
        assertEquals("'+1+1", TakeoffSanitizerAndExport.sanitizeCsvCell("+1+1"))
        assertEquals("'-2", TakeoffSanitizerAndExport.sanitizeCsvCell("-2"))
        assertEquals("'@SUM(A1)", TakeoffSanitizerAndExport.sanitizeCsvCell("@SUM(A1)"))
        assertEquals("' =1", TakeoffSanitizerAndExport.sanitizeCsvCell(" =1"))
        assertEquals("\"'=1,2\"", TakeoffSanitizerAndExport.sanitizeCsvCell("=1,2"))
        assertEquals("Master Bedroom", TakeoffSanitizerAndExport.sanitizeCsvCell("Master Bedroom"))
    }

    @Test
    fun csvImporter_parsesValidScheduleAndRejectsOversizedPayload() {
        val csv = """
            Room,LengthFt,WidthFt,CeilingFt,Doors
            Kitchen,16,12,9,2
            Hall Wall,10,0,9,1
        """.trimIndent()
        val res = TakeoffSanitizerAndExport.importRoomsFromCsv(csv)
        assertTrue(res is CsvImportResult.Success)
        val rooms = (res as CsvImportResult.Success).rooms
        assertEquals(2, rooms.size)
        assertEquals("Kitchen", rooms[0].name)
        assertEquals(2, rooms[0].openings.size)
        assertTrue(rooms[1].isSingleWallOnly)

        val oversized = "A".repeat(600 * 1024)
        val err = TakeoffSanitizerAndExport.importRoomsFromCsv(oversized)
        assertTrue(err is CsvImportResult.Error)
    }

    @Test
    fun jsonBackup_roundTripsCleanly() {
        val room = RoomSpec(
            id = "b1",
            name = "Backup Room",
            lengthFt = 14.0,
            widthFt = 11.0,
            ceilingHeightFt = 8.0,
        )
        val payload = JobBackupPayload(
            jobName = "West Oak Condo",
            clientName = "Acme Builders",
            rooms = listOf(room),
        )
        val encoded = TakeoffSanitizerAndExport.encodeBackup(payload)
        val decoded = TakeoffSanitizerAndExport.decodeBackup(encoded)
        assertEquals(payload.jobName, decoded?.jobName)
        assertEquals(1, decoded?.rooms?.size)
        assertEquals("Backup Room", decoded?.rooms?.firstOrNull()?.name)
    }
}
