# Install Xenium Ranger on a Linux cluster and import a Cellpose segmentation
#
# Xenium Ranger makes a new Xenium output folder with another cell segmentation (step 2 of the
# workflow): new cell IDs, cell outlines, a new cell-by-gene matrix and transcripts assigned to
# the new cells. Adapt the paths and the version to your system.

# Folder to install in
cd /path/to/tools

# Download Xenium Ranger. The download link is personal and expires: get one from
# https://www.10xgenomics.com/support/software/xenium-ranger/downloads
wget -O xeniumranger-4.0.0.tar.gz "<download link>"

# Unpack (https://www.10xgenomics.com/support/software/xenium-ranger/downloads/XR-installation)
tar -xvf xeniumranger-4.0.0.tar.gz
export PATH=/path/to/tools/xeniumranger-xenium4.0:$PATH

# Check the installation
xeniumranger --help

# Import the segmentation into a new output folder, named by --id, in the current folder.
# --xenium-bundle is the original Xenium output folder of the section.
# --cells is the cell segmentation: here the GeoJSON exported from QuPath after Cellpose
# (File > Export objects as GeoJSON); a label image (TIFF) also works. See
# https://www.10xgenomics.com/support/software/xenium-ranger/latest/analysis/running-pipelines/XR-import-segmentation
# for the options, for example --nuclei, --expansion-distance and --units.
cd /path/to/xenium/run
xeniumranger import-segmentation \
  --id=sample1-cellpose-segmentation \
  --xenium-bundle=/path/to/xenium/run/output-sample1 \
  --cells=/path/to/sample1_cellpose_cells.geojson
