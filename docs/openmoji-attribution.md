# OpenMoji vector illustrations

The curriculum illustrations in `app/src/main/res/drawable/openmoji_*.xml` are converted Android VectorDrawable versions of selected **OpenMoji color SVGs, release 17.0.0**.

- Project: [OpenMoji](https://github.com/hfg-gmuend/openmoji)
- Source package: [`openmoji@17.0.0`](https://registry.npmjs.org/openmoji/-/openmoji-17.0.0.tgz)
- License: Creative Commons Attribution-ShareAlike 4.0 International (CC BY-SA 4.0)
- License text shipped at `app/src/main/assets/illustrations/OpenMoji-LICENSE.txt`
- The curriculum-key-to-vector mapping is maintained in `OpenMojiIllustrationResources.kt`.

The SVGs were converted to Android VectorDrawable XML using `svg2vectordrawable@2.9.1` (MIT), so the illustrations remain resolution-independent in the Android app. The converter is a development-time tool and is not included as a runtime dependency.

OpenMoji graphics were created by the OpenMoji project and contributors. The selected, converted graphics are provided under CC BY-SA 4.0; any redistribution of these adapted graphics must retain attribution and comply with that license. Other application code and assets are not relicensed by this attribution notice.
