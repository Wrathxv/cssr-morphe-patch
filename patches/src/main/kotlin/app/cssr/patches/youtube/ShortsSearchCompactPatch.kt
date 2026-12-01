/*
 * CSSR — Compact Shorts Search Results
 * Experimental Morphe patch.
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.cssr.patches.youtube

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val EXTENSION_CLASS = "Lapp/cssr/extension/youtube/ShortsSearchCompactRuntime;"
private const val RECYCLER_VIEW_CLASS = "Landroid/support/v7/widget/RecyclerView;"
private const val CANVAS_CLASS = "Landroid/graphics/Canvas;"

private val YOUTUBE_EXPERIMENTAL = Compatibility(
    name = "YouTube",
    packageName = "com.google.android.youtube",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF0000,
    targets = listOf(AppTarget(version = null, isExperimental = true))
)

private fun hookRecyclerViewDraw() {
    mutableClassDefBy(RECYCLER_VIEW_CLASS).apply {
        val callback = "$EXTENSION_CLASS->onRecyclerViewDraw($RECYCLER_VIEW_CLASS$CANVAS_CLASS)V"
        val method = methods.firstOrNull {
            it.name == "onDraw" && it.returnType == "V" && it.parameterTypes == listOf(CANVAS_CLASS)
        }
        if (method != null) {
            method.addInstruction(0, "invoke-static/range { p0 .. p1 }, $callback")
        } else {
            methods.add(
                ImmutableMethod(
                    type, "onDraw", listOf(ImmutableMethodParameter(CANVAS_CLASS, null, null)),
                    "V", AccessFlags.PROTECTED.value, null, null, MutableMethodImplementation(2)
                ).toMutable().apply {
                    addInstructions(0, """
                        invoke-super { p0, p1 }, Landroid/view/View;->onDraw($CANVAS_CLASS)V
                        invoke-static { p0, p1 }, $callback
                        return-void
                    """.trimIndent())
                }
            )
        }
    }
}

@Suppress("unused")
val shortsSearchCompactPatch = patch(
    name = "Compact Shorts search results",
    description = "Experimental: restores a one-row Shorts strip in detected landscape tablet search grids.",
    default = false
) {
    compatibleWith(YOUTUBE_EXPERIMENTAL)
    extendWith("extensions/extension.mpe")
    execute { hookRecyclerViewDraw() }
}
