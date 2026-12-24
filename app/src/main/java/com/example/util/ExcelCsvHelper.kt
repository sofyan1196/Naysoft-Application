package com.example.util

import android.content.Context
import android.net.Uri
import android.util.Xml
import com.example.data.local.CategoryEntity
import com.example.data.local.ProductEntity
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedReader
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class ImportedProductRow(
    val rowNumber: Int,
    val name: String,
    val sku: String,
    val categoryName: String,
    val sellPrice: Long,
    val wholesalePrice: Long = 0L,
    val costPrice: Long = 0L,
    val stock: Int = 0,
    val minStock: Int = 5,
    val unit: String = "pcs",
    val trackStock: Boolean = true,
    val expiryDateMillis: Long? = null,
    val priceNote: String = ""
)

data class ImportParseResult(
    val rows: List<ImportedProductRow>,
    val errors: List<String>
)

object ExcelCsvHelper {

    val HEADERS = listOf(
        "Nama",
        "SKU",
        "Kategori",
        "Harga Jual",
        "Harga Grosir",
        "Harga Modal",
        "Stok",
        "Stok Minimum",
        "Satuan",
        "Tanpa Stok",
        "Kadaluarsa(YYYY-MM-DD)",
        "Catatan Harga"
    )

    private val SAMPLE_ROWS = listOf(
        listOf("Kopi Sachet Renteng", "KS-001", "Minuman", "15000", "13500", "11500", "40", "10", "renteng", "TIDAK", "2027-06-30", "Harga promo akhir bulan"),
        listOf("Minyak Goreng 1L", "MG-001", "Sembako", "18000", "16800", "15200", "30", "8", "botol", "TIDAK", "2027-12-31", "Grosir min 6 botol"),
        listOf("Jasa Antar Kurir", "JS-002", "Jasa & Layanan", "10000", "0", "0", "0", "0", "trip", "YA", "", "Tanpa stok fisik")
    )

    private val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun parseImportFile(context: Context, uri: Uri, fileName: String): ImportParseResult {
        return try {
            val lower = fileName.lowercase(Locale.ROOT)
            val rawRows = context.contentResolver.openInputStream(uri)?.use { stream ->
                if (lower.endsWith(".xlsx")) {
                    parseXlsxRows(stream)
                } else {
                    parseCsvRows(stream)
                }
            } ?: return ImportParseResult(emptyList(), listOf("Gagal membuka file."))
            convertToProducts(rawRows)
        } catch (e: Exception) {
            ImportParseResult(emptyList(), listOf("Gagal membaca file: ${e.localizedMessage ?: "Format tidak dikenali"}"))
        }
    }

    private fun parseCsvRows(inputStream: InputStream): List<List<String>> {
        val reader = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8))
        val text = reader.readText().removePrefix("\uFEFF")
        val lines = mutableListOf<List<String>>()
        val firstNonEmpty = text.lineSequence().firstOrNull { it.isNotBlank() } ?: return emptyList()
        val delimiter = if (firstNonEmpty.count { it == ';' } > firstNonEmpty.count { it == ',' }) ';' else ','

        val currentRow = mutableListOf<String>()
        val cell = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            when {
                ch == '"' -> {
                    if (inQuotes && i + 1 < text.length && text[i + 1] == '"') {
                        cell.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                ch == delimiter && !inQuotes -> {
                    currentRow.add(cell.toString().trim())
                    cell.setLength(0)
                }
                (ch == '\n' || ch == '\r') && !inQuotes -> {
                    if (ch == '\r' && i + 1 < text.length && text[i + 1] == '\n') i++
                    currentRow.add(cell.toString().trim())
                    cell.setLength(0)
                    if (currentRow.any { it.isNotBlank() }) {
                        lines.add(currentRow.toList())
                    }
                    currentRow.clear()
                }
                else -> cell.append(ch)
            }
            i++
        }
        if (cell.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(cell.toString().trim())
            if (currentRow.any { it.isNotBlank() }) {
                lines.add(currentRow.toList())
            }
        }
        return lines
    }

    private fun parseXlsxRows(inputStream: InputStream): List<List<String>> {
        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(inputStream).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    val key = entry.name.trimStart('/')
                    if (key == "xl/sharedStrings.xml" || key.startsWith("xl/worksheets/sheet")) {
                        entries[key] = zip.readBytes()
                    }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        val sharedStrings = entries["xl/sharedStrings.xml"]?.let { parseSharedStrings(it) } ?: emptyList()
        val sheetBytes = entries["xl/worksheets/sheet1.xml"]
            ?: entries.entries.firstOrNull { it.key.startsWith("xl/worksheets/sheet") }?.value
            ?: throw IllegalStateException("Lembar kerja (sheet) tidak ditemukan di file .xlsx")
        return parseWorksheetXml(sheetBytes, sharedStrings)
    }

    private fun parseSharedStrings(bytes: ByteArray): List<String> {
        val list = mutableListOf<String>()
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(bytes), "UTF-8")
        var inSi = false
        var inT = false
        val current = StringBuilder()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "si" -> { inSi = true; current.setLength(0) }
                    "t" -> if (inSi) inT = true
                }
                XmlPullParser.TEXT -> if (inSi && inT) current.append(parser.text)
                XmlPullParser.END_TAG -> when (parser.name) {
                    "t" -> inT = false
                    "si" -> {
                        inSi = false
                        list.add(current.toString())
                    }
                }
            }
            event = parser.next()
        }
        return list
    }

    private fun parseWorksheetXml(bytes: ByteArray, sharedStrings: List<String>): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(bytes), "UTF-8")

        var currentRowCells = mutableMapOf<Int, String>()
        var cellColIndex = 0
        var cellType = ""
        var inV = false
        var inT = false
        val valueBuf = StringBuilder()

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "row" -> currentRowCells = mutableMapOf()
                    "c" -> {
                        val ref = parser.getAttributeValue(null, "r").orEmpty()
                        cellColIndex = columnIndexFromRef(ref)
                        cellType = parser.getAttributeValue(null, "t").orEmpty()
                        valueBuf.setLength(0)
                    }
                    "v" -> inV = true
                    "t" -> inT = true
                }
                XmlPullParser.TEXT -> if (inV || inT) valueBuf.append(parser.text)
                XmlPullParser.END_TAG -> when (parser.name) {
                    "v" -> inV = false
                    "t" -> inT = false
                    "c" -> {
                        val raw = valueBuf.toString().trim()
                        val resolved = when (cellType) {
                            "s" -> raw.toIntOrNull()?.let { sharedStrings.getOrNull(it) }.orEmpty()
                            "b" -> if (raw == "1") "YA" else "TIDAK"
                            else -> raw
                        }
                        if (cellColIndex >= 0) {
                            currentRowCells[cellColIndex] = resolved
                        }
                    }
                    "row" -> {
                        if (currentRowCells.isNotEmpty()) {
                            val maxCol = currentRowCells.keys.maxOrNull() ?: 0
                            val rowList = (0..maxCol).map { currentRowCells[it].orEmpty().trim() }
                            if (rowList.any { it.isNotBlank() }) rows.add(rowList)
                        }
                    }
                }
            }
            event = parser.next()
        }
        return rows
    }

    private fun columnIndexFromRef(ref: String): Int {
        val letters = ref.takeWhile { it.isLetter() }.uppercase(Locale.ROOT)
        if (letters.isEmpty()) return 0
        var col = 0
        letters.forEach { ch ->
            col = col * 26 + (ch - 'A' + 1)
        }
        return (col - 1).coerceAtLeast(0)
    }

    private fun convertToProducts(rawRows: List<List<String>>): ImportParseResult {
        if (rawRows.isEmpty()) return ImportParseResult(emptyList(), listOf("File kosong."))
        val startIndex = if (rawRows.first().firstOrNull()?.lowercase(Locale.ROOT)?.contains("nama") == true) 1 else 0
        val parsed = mutableListOf<ImportedProductRow>()
        val errors = mutableListOf<String>()

        for (idx in startIndex until rawRows.size) {
            val cols = rawRows[idx]
            val rowNo = idx + 1
            val name = cols.getOrNull(0).orEmpty().trim()
            if (name.isBlank()) {
                errors.add("Baris $rowNo: Nama produk kosong.")
                continue
            }
            val sellPrice = parseNumber(cols.getOrNull(3))
            if (sellPrice <= 0L) {
                errors.add("Baris $rowNo ($name): Harga jual tidak valid.")
                continue
            }
            val wholesalePrice = parseNumber(cols.getOrNull(4))
            val costPrice = parseNumber(cols.getOrNull(5))
            val stock = parseNumber(cols.getOrNull(6)).toInt().coerceAtLeast(0)
            val minStock = parseNumber(cols.getOrNull(7)).toInt().let { if (cols.getOrNull(7).isNullOrBlank()) 5 else it.coerceAtLeast(0) }
            val unit = cols.getOrNull(8).orEmpty().trim().ifBlank { "pcs" }
            val noStockRaw = cols.getOrNull(9).orEmpty().trim().lowercase(Locale.ROOT)
            val isNoStock = noStockRaw in setOf("ya", "yes", "true", "1", "tanpa stok", "y")
            val expMillis = cols.getOrNull(10).orEmpty().trim().takeIf { it.isNotBlank() }?.let { rawDate ->
                try {
                    dateFmt.parse(rawDate)?.time
                } catch (_: Exception) {
                    null
                }
            }
            val priceNote = cols.getOrNull(11).orEmpty().trim()
            val sku = cols.getOrNull(1).orEmpty().trim().ifBlank {
                "IMP-${String.format(Locale.US, "%03d", rowNo)}"
            }
            val category = cols.getOrNull(2).orEmpty().trim().ifBlank { "Umum" }

            parsed.add(
                ImportedProductRow(
                    rowNumber = rowNo,
                    name = name,
                    sku = sku,
                    categoryName = category,
                    sellPrice = sellPrice,
                    wholesalePrice = wholesalePrice,
                    costPrice = costPrice,
                    stock = stock,
                    minStock = minStock,
                    unit = unit,
                    trackStock = !isNoStock,
                    expiryDateMillis = expMillis,
                    priceNote = priceNote
                )
            )
        }
        return ImportParseResult(parsed, errors)
    }

    private fun parseNumber(raw: String?): Long {
        if (raw.isNullOrBlank()) return 0L
        val clean = raw.trim().replace("Rp", "", ignoreCase = true).trim()
        // Handle Excel floats like "15000.0"
        val asDouble = clean.replace(",", ".").toDoubleOrNull()
        if (asDouble != null && !clean.matches(Regex("^\\d{1,3}(\\.\\d{3})+$"))) {
            return asDouble.toLong().coerceAtLeast(0L)
        }
        return clean.filter { it.isDigit() }.toLongOrNull() ?: 0L
    }

    // --- Export & Template Writers ---

    fun writeTemplateCsv(outputStream: OutputStream) {
        writeCsvTable(outputStream, listOf(HEADERS) + SAMPLE_ROWS)
    }

    fun writeProductsCsv(
        outputStream: OutputStream,
        products: List<ProductEntity>,
        categories: List<CategoryEntity>
    ) {
        val catMap = categories.associateBy { it.id }
        val dataRows = products.map { p -> productToRow(p, catMap[p.categoryId]?.name ?: "Umum") }
        writeCsvTable(outputStream, listOf(HEADERS) + dataRows)
    }

    private fun writeCsvTable(outputStream: OutputStream, rows: List<List<String>>) {
        outputStream.bufferedWriter(Charsets.UTF_8).use { writer ->
            rows.forEach { row ->
                val line = row.joinToString(",") { cell ->
                    if (cell.contains(',') || cell.contains('"') || cell.contains('\n')) {
                        "\"${cell.replace("\"", "\"\"")}\""
                    } else {
                        cell
                    }
                }
                writer.write(line)
                writer.newLine()
            }
        }
    }

    fun writeTemplateXlsx(outputStream: OutputStream) {
        writeXlsxTable(outputStream, listOf(HEADERS) + SAMPLE_ROWS)
    }

    fun writeProductsXlsx(
        outputStream: OutputStream,
        products: List<ProductEntity>,
        categories: List<CategoryEntity>
    ) {
        val catMap = categories.associateBy { it.id }
        val dataRows = products.map { p -> productToRow(p, catMap[p.categoryId]?.name ?: "Umum") }
        writeXlsxTable(outputStream, listOf(HEADERS) + dataRows)
    }

    private fun productToRow(p: ProductEntity, catName: String): List<String> {
        val expStr = p.expiryDateMillis?.let { dateFmt.format(Date(it)) }.orEmpty()
        return listOf(
            p.name,
            p.sku,
            catName,
            p.sellPrice.toString(),
            p.wholesalePrice.toString(),
            p.costPrice.toString(),
            p.stock.toString(),
            p.minStock.toString(),
            p.unit,
            if (!p.trackStock) "YA" else "TIDAK",
            expStr,
            p.priceNote
        )
    }

    private fun xmlEscape(s: String): String =
        s.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")

    private fun colLetters(colIndex: Int): String {
        var n = colIndex
        val sb = StringBuilder()
        while (n >= 0) {
            sb.insert(0, ('A' + (n % 26)))
            n = (n / 26) - 1
        }
        return sb.toString()
    }

    private fun writeXlsxTable(outputStream: OutputStream, rows: List<List<String>>) {
        val sheetXml = buildString {
            append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>""")
            rows.forEachIndexed { rIdx, row ->
                val rowNum = rIdx + 1
                append("""<row r="$rowNum">""")
                row.forEachIndexed { cIdx, value ->
                    val ref = "${colLetters(cIdx)}$rowNum"
                    val isNumeric = rIdx > 0 && cIdx in 3..7 && value.matches(Regex("^\\d+$"))
                    if (isNumeric) {
                        append("""<c r="$ref"><v>$value</v></c>""")
                    } else {
                        append("""<c r="$ref" t="inlineStr"><is><t>${xmlEscape(value)}</t></is></c>""")
                    }
                }
                append("</row>")
            }
            append("</sheetData></worksheet>")
        }

        val contentTypes = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>"""

        val rootRels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

        val workbook = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets><sheet name="Produk" sheetId="1" r:id="rId1"/></sheets>
</workbook>"""

        val workbookRels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
</Relationships>"""

        ZipOutputStream(outputStream).use { zip ->
            fun addEntry(path: String, xml: String) {
                zip.putNextEntry(ZipEntry(path))
                zip.write(xml.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            addEntry("[Content_Types].xml", contentTypes)
            addEntry("_rels/.rels", rootRels)
            addEntry("xl/workbook.xml", workbook)
            addEntry("xl/_rels/workbook.xml.rels", workbookRels)
            addEntry("xl/worksheets/sheet1.xml", sheetXml)
        }
    }
}
