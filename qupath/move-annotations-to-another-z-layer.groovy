/*
 * Move all annotations of the current image to another z-plane.
 *
 * QuPath stores each annotation on one z-plane. Annotations drawn or imported on one plane of a
 * z-stack are not shown on the others; this script moves them all to plane Z_PLANE.
 * Run in QuPath through Automate > Script editor, with the image open.
 */

/************ USER PARAMS ************/
def Z_PLANE = 2   // target z-plane (0 is the first)
/*************************************/

import qupath.lib.regions.ImagePlane

def imageData = getCurrentImageData()
def hierarchy = imageData.getHierarchy()

hierarchy.getAnnotationObjects().forEach { annotation ->
    def roi = annotation.getROI()
    // Keep the time point; set the z-plane
    def newPlane = ImagePlane.getPlane(Z_PLANE, roi.getImagePlane().getT())
    annotation.setROI(roi.updatePlane(newPlane))
}

hierarchy.fireHierarchyChangedEvent(this)
println "Moved annotations to z-plane ${Z_PLANE}"
