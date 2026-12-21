# Set up the Cellpose extension of QuPath
#
# Used for cell segmentation of the Xenium DAPI image (step 1 of the workflow).
# Based on the instructions at https://github.com/BIOP/qupath-extension-cellpose
# Tested on macOS

# Make a conda (mamba) environment with Cellpose (https://github.com/mouseland/cellpose#Installation)
mamba create -n cellpose python=3.10
mamba activate cellpose
# Pinned to the version used: Cellpose 4 has a different default model
python -m pip install 'cellpose[gui]==3.1.1.1'

# Needed for the quality control of the extension
mamba install scikit-image

# The Python of this environment, to enter in QuPath below
which python
# for example /path/to/miniforge3/envs/cellpose/bin/python

# Download the extension from https://github.com/biop/qupath-extension-cellpose/releases
# Unzip it and drop the .jar file onto the QuPath window; QuPath places it in its extensions folder.
# In QuPath, go to Extensions > Manage extensions and click "Open extension directory".
# Move the .py file of the extension into that folder as well, and restart QuPath.

# In QuPath, go to Edit > Preferences > Cellpose/Omnipose and enter the Python path from above.

# Run Cellpose once outside QuPath, so the model is downloaded
python -m cellpose
# Demo: https://github.com/mouseland/cellpose?tab=readme-ov-file#step-by-step-demo

# Using the extension:
# https://github.com/BIOP/qupath-extension-cellpose?tab=readme-ov-file#using-the-cellpose-qupath-extension
#
# - The extension only runs in a QuPath project: first create a project, then add the image.
#   Results are saved in the project folder.
# - It needs a parent annotation to run in: draw one, or use
#   Objects > Annotations... > Create full image annotation.
# - Start from Extensions > Cellpose > Cellpose detection script template. The settings used
#   in this workflow (lines to uncomment or edit in the template):
#     .channels( 0 )
#     .tileSize( 1024 )
#     .cellExpansion( 5.0 )
#   The template's .measureIntensity() is not needed for the Xenium DAPI image.
# - Click Run. When done, export the outlines with File > Export objects as GeoJSON, for the
#   Xenium Ranger import (setup/install-xenium-ranger.sh).
