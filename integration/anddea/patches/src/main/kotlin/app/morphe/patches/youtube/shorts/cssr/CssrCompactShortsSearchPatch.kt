/*
 * CSSR — Andrea RVX integration hook
 * GPL-3.0-only
 */
package app.morphe.patches.youtube.shorts.cssr

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.youtube.utils.extension.Constants.EXTENSION_PATH
import app.morphe.util.fingerprint.methodOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val RECYCLER_VIEW = "Landroid/support/v7/widget/RecyclerView;"
private const val CANVAS = "Landroid/graphics/Canvas;"
private const val CSSR_RUNTIME =
    "Lapp/morphe/extension/youtube/patches/shorts/CssrShortsSearch;"

@Suppress("unused")
val cssrCompactShortsSearchPatch = bytecodePatch(
    name = "CSSR - Compact Shorts search results",
    description = "Adds an RVX setting to compact Shorts-only search grids on landscape tablets."
) {
    execute {
        // Hook RecyclerView.onDraw(Canvas) so the runtime setting can be checked live.
        val target = mutableClassDefBy(RECYCLER_VIEW).methods.firstOrNull {
            it.name == "onDraw" && it.returnType == "V" &&
                it.parameterTypes == listOf(CANVAS)
        } ?: throw app.morphe.patcher.patch.PatchException(
            "CSSR: RecyclerView.onDraw(Canvas) was not found; target APK may use AndroidX."
        )

        target.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, " +
                "$CSSR_RUNTIME->onRecyclerViewDraw($RECYCLER_VIEW$CANVAS)V"
        )
    }
}
