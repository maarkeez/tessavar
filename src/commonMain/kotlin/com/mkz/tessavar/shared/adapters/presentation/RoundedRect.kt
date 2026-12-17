package com.mkz.tessavar.shared.adapters.presentation

import korlibs.graphics.FragmentShaderDefault
import korlibs.graphics.VertexShaderDefault
import korlibs.graphics.shader.Precision
import korlibs.graphics.shader.Program
import korlibs.graphics.shader.UniformBlock
import korlibs.graphics.shader.VarType
import korlibs.graphics.shader.Varying
import korlibs.image.color.Colors
import korlibs.image.color.RGBA
import korlibs.korge.render.BatchBuilder2D
import korlibs.korge.render.RenderContext
import korlibs.korge.view.Container
import korlibs.korge.view.RectBase
import korlibs.korge.view.ViewDslMarker
import korlibs.korge.view.addTo
import korlibs.math.geom.Size
import korlibs.math.geom.Vector4F
import kotlin.math.ceil
import kotlin.math.min

class RoundedRect(
    size: Size,
    radius: Double,
    fill: RGBA = Colors.WHITE,
    stroke: RGBA = Colors.WHITE,
    strokeThickness: Double = 0.0,
) : RectBase() {
    companion object {
        private const val UNIFORM_BLOCK_LOCATION = 6

        private val v_FromCenter = Varying("v_FromCenter", VarType.Float2, precision = Precision.HIGH)

        private val PROGRAM =
            Program(
                name = "RoundedRect",
                vertex =
                    VertexShaderDefault {
                        SET(v_FromCenter, a_Tex)
                        SET(BatchBuilder2D.v_ColMul, vec4(BatchBuilder2D.a_ColMul["rgb"] * BatchBuilder2D.a_ColMul["a"], BatchBuilder2D.a_ColMul["a"]))
                        SET(out, (u_ProjMat * u_ViewMat) * vec4(a_Pos, 0f.lit, 1f.lit))
                    },
                fragment =
                    FragmentShaderDefault {
                        val halfSize = Uniforms.u_Shape["xy"]
                        val radius = Uniforms.u_Shape["z"]
                        val halfStroke = Uniforms.u_Shape["w"]
                        val corner = TEMP(abs(v_FromCenter) - halfSize + vec2(radius, radius))
                        val distance = TEMP(min(max(corner.x, corner.y), 0f.lit) + length(max(corner, vec2(0f.lit, 0f.lit))) - radius)
                        val fillCoverage = TEMP(clamp(0.5f.lit - distance * Uniforms.u_PixelsPerPoint, 0f.lit, 1f.lit))
                        val strokeCoverage = TEMP(clamp(0.5f.lit - (abs(distance) - halfStroke) * Uniforms.u_PixelsPerPoint, 0f.lit, 1f.lit))
                        val strokeColor = TEMP(Uniforms.u_Stroke * strokeCoverage)
                        SET(out, (strokeColor + Uniforms.u_Fill * fillCoverage * (1f.lit - strokeColor["a"])) * BatchBuilder2D.v_ColMul)
                    },
            )
    }

    private object Uniforms : UniformBlock(fixedLocation = UNIFORM_BLOCK_LOCATION) {
        val u_Shape by vec4()
        val u_Fill by vec4()
        val u_Stroke by vec4()
        val u_PixelsPerPoint by float()
    }

    val radius: Double = radius

    var fill: RGBA = fill
        set(value) {
            field = value
            invalidateRender()
        }

    var stroke: RGBA = stroke
        set(value) {
            field = value
            invalidateRender()
        }

    val strokeThickness: Double = strokeThickness

    override var unscaledSize: Size = size
        set(value) {
            field = value
            dirtyVertices = true
            invalidateLocalBounds()
            invalidateRender()
        }

    override val bwidth: Float get() = unscaledSize.width.toFloat()
    override val bheight: Float get() = unscaledSize.height.toFloat()

    init {
        program = PROGRAM
    }

    override fun computeVertices() {
        val margin = ceil(strokeThickness / 2).toFloat() + 1f
        val right = bwidth / 2 + margin
        val bottom = bheight / 2 + margin
        vertices.quad(0, sLeft - margin, sTop - margin, right * 2, bottom * 2, globalMatrix, -right, -bottom, right, -bottom, -right, bottom, right, bottom, renderColorMul)
    }

    override fun drawVertices(ctx: RenderContext) {
        ctx.flush()
        ctx[Uniforms].pushTemp({
            it[u_Shape] = Vector4F(bwidth / 2, bheight / 2, min(radius, min(width, height) / 2).toFloat(), strokeThickness.toFloat() / 2)
            it[u_Fill] = fill.premultiplied
            it[u_Stroke] = if (strokeThickness > 0) stroke.premultiplied else Colors.TRANSPARENT.premultiplied
            it[u_PixelsPerPoint] = (globalMatrix.toTransform().scaleAvg * ctx.bp.globalToWindowScaleAvg).toFloat()
        }) {
            super.drawVertices(ctx)
            ctx.flush()
        }
    }
}

inline fun Container.roundedRect(
    size: Size,
    radius: Double,
    fill: RGBA = Colors.WHITE,
    stroke: RGBA = Colors.WHITE,
    strokeThickness: Double = 0.0,
    callback: @ViewDslMarker RoundedRect.() -> Unit = {},
): RoundedRect = RoundedRect(size, radius, fill, stroke, strokeThickness).addTo(this, callback)

inline fun Container.disc(
    radius: Double,
    fill: RGBA = Colors.WHITE,
    stroke: RGBA = Colors.WHITE,
    strokeThickness: Double = 0.0,
    callback: @ViewDslMarker RoundedRect.() -> Unit = {},
): RoundedRect = roundedRect(Size(radius * 2, radius * 2), radius, fill, stroke, strokeThickness, callback)
