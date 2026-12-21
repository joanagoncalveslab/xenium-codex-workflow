# xenium-codex-workflow: integrating Xenium with registered CODEX imaging

This repository describes a workflow that combines 10x Genomics Xenium in situ transcriptomics with CODEX (PhenoCycler) protein imaging of the same tissue section, and holds its scripts. It was developed by Roy Lardenoije at the Gonçalves Lab, Delft University of Technology.

The scripts are templates: set the paths at the top of each one to your own data. Several steps use graphical tools (QuPath, image2image), and their procedures are described here and in the notebooks.

## The workflow

The key idea: the cell segmentation of the Xenium data is also used to measure the CODEX image channels, after the CODEX image is registered to the Xenium image. Each cell then has both its transcripts and its protein intensities, linked by the Xenium cell ID.

| Step | What happens | Tool | In this repository |
|---|---|---|---|
| 1. Cell segmentation | Cellpose segmentation of the Xenium DAPI image, run in QuPath | [QuPath](https://qupath.github.io) with the [Cellpose extension](https://github.com/BIOP/qupath-extension-cellpose) | Setup and settings: `setup/setup-cellpose-qupath-extension.sh` |
| 2. Xenium output with the new segmentation | The QuPath outlines are imported into a new Xenium output folder, with new cell IDs and transcripts assigned to the new cells | [Xenium Ranger](https://www.10xgenomics.com/support/software/xenium-ranger) `import-segmentation` | `setup/install-xenium-ranger.sh` |
| 3. Registration | The CODEX image is registered to the Xenium DAPI image (rigid, then affine) and exported on the Xenium image grid | [image2image](https://github.com/vandeplaslab/image2image) (Elastix) | Graphical app; no script |
| 4. Cell outlines for QuPath | The Xenium cell outlines (`cell_boundaries.parquet`) are converted to GeoJSON, keeping the Xenium cell IDs | [murki](https://gitlab.ewi.tudelft.nl/goncalveslab/project-2022-human-molecular-atlases/murki) | `notebooks/codex-quantification-preparation.ipynb` |
| 5. Protein quantification | Mean CODEX intensity per cell and channel, within the Xenium cell outlines | QuPath | The QuPath measurement script is based on the procedure from [Pham et al. (2025)](https://doi.org/10.1101/2025.04.07.647675). Alternative in Python: `notebooks/codex-quantification-python.ipynb` |
| 6. Background regions | Intensities in hand-drawn background regions, for a per-channel background correction | QuPath | Procedure in `notebooks/codex-quantification-preparation.ipynb`; script `qupath/perform_background_intensity_measurements_for_mask_on_current_image.groovy`. The correction was not applied, so this step is untested. |
| 7. Channel inspection | Each CODEX channel is judged by eye: include, uncertain or exclude | Image viewer | No script |
| 8. Protein processing | Channel selection, normalization and clustering of the protein data | Python ([scanpy](https://scanpy.readthedocs.io)) | Based on the procedure from [Pham et al. (2025)](https://doi.org/10.1101/2025.04.07.647675) |
| 9. Transcriptomics processing | Cell filtering, normalization and clustering of all sections together, and cell types with RCTD | R ([Seurat](https://satijalab.org/seurat/), [spacexr](https://github.com/dmcable/spacexr)) | `analysis/xenium-cellpose-seurat-analysis.rmd` |
| Helper | Moves QuPath annotations to another z-plane | QuPath | `qupath/move-annotations-to-another-z-layer.groovy` |

The transcriptomics (step 9) and protein (step 8) results are linked by the Xenium cell ID: in the Seurat objects cells are named `<section>_<cell_id>`, in the protein tables by `cell_id`.

## Contents

```
LICENSE   BSD 2-Clause License
setup/
  setup-cellpose-qupath-extension.sh   step 1
  install-xenium-ranger.sh   step 2
notebooks/
  codex-quantification-preparation.ipynb   steps 4 to 6
  codex-quantification-python.ipynb  step 5, in Python
qupath/
  perform_background_intensity_measurements_for_mask_on_current_image.groovy   step 6
  move-annotations-to-another-z-layer.groovy   helper
analysis/
  xenium-cellpose-seurat-analysis.rmd  step 9
```

No data is included.

## Requirements

Versions used:

| Software | Version | Step |
|---|---|---|
| QuPath | 0.6.0 | 1, 5, 6 |
| Cellpose | 3.1.1.1 | 1 |
| QuPath Cellpose extension | 0.11.0 | 1 |
| Xenium Ranger | 4.0.0 | 2 |
| image2image | 0.1.10 | 3 |
| Python | 3.13.9 (steps 4, 8), 3.10.14 (step 5) | 4, 5, 8 |
| murki | not recorded | 4 |
| numpy | 2.2.6 | 5 |
| pandas | 2.3.3 | 5 |
| pyarrow (reads the Parquet files) | 17.0.0 | 5 |
| tifffile | 2024.8.30 | 5 |
| imagecodecs (reads compressed TIFF files) | 2024.6.1 | 5 |
| zarr | 2.18.2 | 5 |
| dask | 2024.8.2 | 5 |
| scikit-image | 0.24.0 | 5 |
| anndata | 0.11.4 | 5 |
| matplotlib | 3.9.2 | 5 |
| scanpy | 1.11.5 | 8 |
| R | 4.4.0 | 9 |
| Seurat | 5.2.1 (SeuratObject 5.0.2) | 9 |
| sctransform | 0.4.1 | 9 |
| leidenbase (Leiden clustering) | 0.1.32 | 9 |
| spacexr (RCTD) | 2.2.1 (GitHub, commit `0a0861e`) | 9 |
| ggplot2 | 3.5.1 | 9 |
| data.table | 1.15.4 | 9 |
| gridExtra | 2.3 | 9 |
| knitr | 1.46 | 9 |

Cellpose (step 1) runs in its own environment with Python 3.10, made by `setup/setup-cellpose-qupath-extension.sh`. The Python quantification (step 5) ran in a different environment than steps 4 and 8, hence the two Python versions.

Optional: the R package glmGamPoi (Bioconductor) makes `SCTransform` faster, but can change its results slightly.

## License

BSD 2-Clause License, see [LICENSE](LICENSE). Copyright (c) 2026, Delft University of Technology.