/*
 * Measure CODEX intensities in background regions.
 *
 * Imports a GeoJSON of background regions (rectangles drawn by hand on the registered CODEX image,
 * class "Background"; see notebooks/codex-quantification-preparation.ipynb), measures the mean,
 * median, standard deviation, variance, minimum and maximum of every channel in each region, and
 * writes them to a TSV file. Intended for a per-channel background correction, which was not
 * applied in the end: this script's output is untested.
 *
 * Run in QuPath (0.6) through Automate > Script editor, with the registered CODEX image open.
 */

/************ USER PARAMS ************/
def SAMPLE       = "sample1"
def GEOJSON_PATH = "/path/to/${SAMPLE}_background_mask.geojson"
def EXPORT_DIR   = "/path/to/output"
def EXPORT_NAME  = "${SAMPLE}_qupath_codex_background.tsv"
/*************************************/

import qupath.lib.io.PathIO
import qupath.lib.objects.PathObject
import qupath.lib.analysis.features.ObjectMeasurements
import static qupath.lib.analysis.features.ObjectMeasurements.Measurements.*
import java.util.EnumSet

// 0) Setup
def imageData = getCurrentImageData()
if (imageData == null) {
    throw new IllegalStateException("Open the CODEX OME-TIFF image first, then run this script.")
}
def server    = imageData.getServer()
def hierarchy = imageData.getHierarchy()

// 1) Import GeoJSON as objects
def file = new File(GEOJSON_PATH)
if (!file.exists()) throw new FileNotFoundException("GeoJSON not found: " + GEOJSON_PATH)

Collection<PathObject> imported
try {
    imported = PathIO.readObjects(file)
} catch (Exception e) {
    throw new RuntimeException("Failed to read objects from ${GEOJSON_PATH}\n${e}")
}
hierarchy.addObjects(imported)
println "Imported ${imported.size()} objects."
fireHierarchyUpdate()

// 2) Filter to valid objects with a real ROI (avoid null ROI error)
def annotations = getAnnotationObjects()
def validAnnotations = annotations.findAll { it.getROI() != null && it.getROI().getArea() > 0 }
def skipped = annotations.size() - validAnnotations.size()
if (skipped > 0) println "Skipping ${skipped} objects without a valid ROI."

// 3) Add intensity measurements
def meas = EnumSet.of(MEAN, MEDIAN, STD_DEV, VARIANCE, MIN, MAX)

// Compute on ROI for all available channels
validAnnotations.each { det ->
    ObjectMeasurements.addIntensityMeasurements(
        server,
        det,          // measure this object only
        1.0,          // downsample (1.0 = native)
        meas,
        null          // channels (null = all)
    )
}
println "Added intensity measurements to ${validAnnotations.size()} annotations."

// 4) Export the measurements of the annotations (written by hand, so it works across QuPath 0.6 versions)
mkdirs(EXPORT_DIR)
def outPath = buildFilePath(EXPORT_DIR, EXPORT_NAME)

// Collect all measurement names seen (union across objects)
def allNames = new LinkedHashSet<String>()
validAnnotations.each { det -> allNames.addAll(det.getMeasurementList().getMeasurementNames()) }

// Build header
def header = new ArrayList<String>()
header.addAll(["Image", "Name", "Class"])
header.addAll(allNames) // all numeric measurements
header.addAll(["ROI_Area", "ROI_X", "ROI_Y", "ROI_Width", "ROI_Height"])  // a few ROI summaries

// Write file
new File(outPath).withPrintWriter { pw ->
    // header
    pw.println(header.join('\t'))

    // rows
    def imageName = getProjectEntry() ? getProjectEntry().getImageName() : (server?.getMetadata()?.getName() ?: "Image")
    validAnnotations.each { det ->
        def row = new ArrayList<String>()
        row << imageName
        row << (det.getName() ?: "")
        row << (det.getPathClass() ? det.getPathClass().toString() : "")

        // measurements (ensure column order matches header)
        def ml = det.getMeasurementList()
        allNames.each { m ->
            def v = ml.get(m as String)   // returns double; NaN if missing
            row << (Double.isNaN(v) ? "" : String.valueOf(v))
        }

        // ROI summaries
        def r = det.getROI()
        if (r != null) {
            row << String.valueOf(r.getArea())
            row << String.valueOf(r.getBoundsX())
            row << String.valueOf(r.getBoundsY())
            row << String.valueOf(r.getBoundsWidth())
            row << String.valueOf(r.getBoundsHeight())
        } else {
            row.addAll(["","","","",""])
        }

        pw.println(row.join('\t'))
    }
}

println "Exported measurements to ${outPath}"
