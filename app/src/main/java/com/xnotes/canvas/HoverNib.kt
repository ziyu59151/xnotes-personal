package com.xnotes.canvas

import com.xnotes.core.stroke.StrokeEngine
import com.xnotes.core.tools.ToolConfig
import com.xnotes.core.tools.Tool
import com.xnotes.core.model.Rgba

/** Hover has no contact pressure; show a neutral-pressure nib, never a document item. */
object HoverNib {
    fun color(config: ToolConfig, tool: Tool, ink: Rgba): Rgba = (config.colorOverride ?: ink).scaleAlpha(
        when {
            tool == Tool.HIGHLIGHTER -> config.highlighterAlpha
            config.opacityEnabled -> config.opacity
            else -> 1.0
        })
    fun radius(config: ToolConfig, zoom: Double): Double =
        (StrokeEngine.halfWidth(config.baseWidth, config.pressureEnabled, config.pressureMinFactor,
            0.0, 0.5, 0.0) * if (config.scale) zoom else 1.0).coerceAtLeast(1.25)
}
