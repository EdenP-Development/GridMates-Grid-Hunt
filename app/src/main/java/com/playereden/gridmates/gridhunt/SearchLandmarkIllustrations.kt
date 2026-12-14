package com.playereden.gridmates.gridhunt

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/** Shared map/guide vector illustrations; geometry is normalized around the canonical point. */
internal val searchIllustratedLandmarkIds = setOf(
    "forked-oak", "stone-arch", "wooden-bridge", "reed-pool", "survey-cabin",
    "fallen-log", "fern-patch", "stone-cairn", "lookout", "trail-shelter",
    "round-pond", "split-boulder", "wildflower-bank", "trail-gate", "hollow-stump", "water-wheel"
)

internal fun DrawScope.drawSearchLandmarkIllustration(id: String, center: Offset, radius: Float) {
    require(id in searchIllustratedLandmarkIds)
    val wood = Color(0xFF98704B)
    val darkWood = Color(0xFF654A35)
    val leaf = Color(0xFF729357)
    val darkLeaf = Color(0xFF456C48)
    val stone = Color(0xFFA9AA98)
    val darkStone = Color(0xFF676F63)
    val water = Color(0xFF79A7AE)
    val roof = Color(0xFFAA7054)
    val ivory = Color(0xFFEADBB1)
    fun p(x: Float, y: Float) = center + Offset(x * radius, y * radius)
    fun line(color: Color, x: Float, y: Float, xx: Float, yy: Float, width: Float = .14f) =
        drawLine(color, p(x,y), p(xx,yy), strokeWidth = radius * width,
            cap = androidx.compose.ui.graphics.StrokeCap.Round)
    fun oval(color: Color, x: Float, y: Float, w: Float, h: Float) =
        drawOval(color, p(x,y), Size(w*radius,h*radius))
    fun rect(color: Color, x: Float, y: Float, w: Float, h: Float) =
        drawRect(color, p(x,y), Size(w*radius,h*radius))
    fun poly(color: Color, vararg xy: Float) {
        val path = Path().apply {
            moveTo(p(xy[0],xy[1]).x,p(xy[0],xy[1]).y)
            for (i in 2 until xy.size step 2) lineTo(p(xy[i],xy[i+1]).x,p(xy[i],xy[i+1]).y)
            close()
        }
        drawPath(path,color)
    }
    fun ring(color: Color, x: Float, y: Float, r: Float, width: Float = .12f) =
        drawCircle(color,r*radius,p(x,y),style=Stroke(width*radius))
    fun dot(color: Color,x: Float,y: Float,r: Float) =
        drawCircle(color,r*radius,p(x,y))
    oval(Color(0x24514536),-.92f,.65f,1.84f,.32f)
    when (id) {
        "forked-oak" -> {
            line(darkWood,0f,.78f,-.42f,-.35f,.25f)
            line(wood,0f,.78f,.43f,-.42f,.22f)
            oval(darkLeaf,-.98f,-.95f,1.03f,.96f)
            oval(leaf,-.04f,-.94f,1.02f,.94f)
            oval(leaf,-.65f,-.73f,.7f,.55f)
            oval(Color(0xFF9DB47B),-.78f,-.78f,.43f,.30f)
            oval(Color(0xFF91AB70),.14f,-.78f,.48f,.32f)
            line(ivory,-.06f,.57f,-.18f,.12f,.055f)
        }
        "stone-arch" -> {
            rect(darkStone,-.85f,-.18f,.46f,.98f)
            rect(stone,.39f,-.18f,.46f,.98f)
            drawArc(stone,180f,180f,false,p(-.67f,-.84f),Size(1.34f*radius,1.34f*radius),style=Stroke(.46f*radius))
            line(darkStone,-.85f,.25f,-.39f,.25f,.08f)
            line(darkStone,.39f,.25f,.85f,.25f,.08f)
            line(Color(0xFFC8C8B4),-.67f,-.16f,-.67f,.13f,.09f)
            line(darkStone,-.22f,-.62f,-.12f,-.40f,.075f)
            line(darkStone,.22f,-.62f,.12f,-.40f,.075f)
        }
        "wooden-bridge" -> {
            rect(darkWood,-.95f,-.45f,1.9f,.9f)
            rect(wood,-.88f,-.28f,1.76f,.56f)
            for (i in -3..3) line(ivory,i*.24f,-.26f,i*.24f,.26f,.055f)
            line(ivory,-.95f,-.46f,.95f,-.46f,.13f)
            line(ivory,-.95f,.46f,.95f,.46f,.13f)
            for (x in listOf(-.82f,.82f)) {
                rect(darkWood,x-.07f,-.53f,.14f,.17f)
                rect(darkWood,x-.07f,.36f,.14f,.17f)
            }
        }
        "reed-pool" -> {
            oval(darkLeaf,-.95f,-.70f,1.9f,1.4f)
            oval(water,-.9f,-.65f,1.8f,1.3f)
            line(Color(0xFFB9D5CE),-.16f,-.28f,.50f,-.28f,.075f)
            line(Color(0xFFB9D5CE),.12f,.11f,.63f,.11f,.065f)
            for(i in 0..3) {
                val x = -.72f+i*.19f
                line(darkLeaf,x,.58f,x-.13f,-.03f,.07f)
                line(wood,x-.13f,-.03f,x-.16f,-.22f,.11f)
            }
        }
        "survey-cabin" -> {
            rect(wood,-.71f,-.21f,1.42f,1.02f)
            poly(roof,-.94f,-.2f,0f,-.95f,.94f,-.2f)
            rect(darkWood,-.18f,.12f,.36f,.69f)
            rect(ivory,.34f,.03f,.23f,.27f)
            for (y in listOf(.0f,.30f,.58f)) line(darkWood,-.68f,y,-.25f,y,.055f)
            line(ivory,-.90f,-.23f,0f,-.91f,.09f)
            line(darkWood,.455f,.04f,.455f,.29f,.05f)
        }
        "fallen-log" -> {
            line(darkWood,-.78f,.36f,.66f,-.34f,.55f)
            line(wood,-.78f,.28f,.66f,-.42f,.35f)
            dot(ivory,.66f,-.34f,.28f)
            ring(wood,.66f,-.34f,.15f,.06f)
            line(darkWood,-.61f,.27f,.29f,-.18f,.075f)
            line(ivory,-.55f,.04f,.22f,-.34f,.055f)
        }
        "fern-patch" -> {
            for(i in -1..1) {
                val x=i*.65f
                line(darkLeaf,0f,.72f,x,-.83f,.09f)
                for(j in 1..4) {
                    val f=j/5f
                    val xx=x*f
                    val yy=.72f-1.55f*f
                    line(leaf,xx,yy,xx-.28f,yy-.22f,.14f)
                    line(darkLeaf,xx,yy,xx+.25f,yy-.21f,.12f)
                }
            }
        }
        "stone-cairn" -> {
            oval(darkStone,-.85f,.28f,1.7f,.55f)
            oval(stone,-.58f,-.15f,1.16f,.5f)
            oval(darkStone,-.36f,-.6f,.72f,.5f)
            oval(stone,-.18f,-.91f,.36f,.37f)
            oval(Color(0xFFD4D1BA),-.57f,.34f,.58f,.14f)
            oval(Color(0xFFC3C4B1),-.37f,-.10f,.47f,.12f)
        }
        "lookout" -> {
            line(darkWood,-.76f,.85f,-.48f,-.28f,.18f)
            line(darkWood,.76f,.85f,.48f,-.28f,.18f)
            line(wood,-.63f,.42f,.54f,-.18f,.1f)
            line(wood,.63f,.42f,-.54f,-.18f,.1f)
            rect(wood,-.8f,-.43f,1.6f,.25f)
            poly(roof,-.91f,-.53f,0f,-.96f,.91f,-.53f)
            line(ivory,-.84f,-.55f,0f,-.94f,.075f)
            line(ivory,-.68f,-.34f,.68f,-.34f,.075f)
        }
        "trail-shelter" -> {
            line(darkWood,-.68f,.77f,-.68f,-.2f,.18f)
            line(darkWood,.68f,.77f,.68f,-.2f,.18f)
            poly(roof,-.98f,-.2f,-.12f,-.87f,.98f,-.2f)
            line(wood,-.84f,.77f,.84f,.77f,.12f)
            line(ivory,-.91f,-.22f,-.12f,-.83f,.075f)
            line(wood,-.67f,.48f,.67f,.48f,.11f)
        }
        "round-pond" -> {
            dot(darkLeaf,0f,0f,.88f)
            dot(water,0f,0f,.76f)
            line(ivory,-.36f,-.19f,.25f,-.19f,.08f)
            line(ivory,-.15f,.2f,.48f,.2f,.08f)
            drawArc(Color(0xFFB1CAC4),205f,105f,false,p(-.60f,-.60f),Size(1.2f*radius,1.2f*radius),style=Stroke(.075f*radius))
        }
        "split-boulder" -> {
            poly(stone,-.9f,.66f,-.97f,-.15f,-.55f,-.76f,-.12f,-.61f,-.28f,.02f,-.05f,.66f)
            poly(darkStone,.15f,.66f,-.07f,.01f,.13f,-.65f,.62f,-.8f,.95f,-.22f,.87f,.66f)
        }
        "wildflower-bank" -> {
            oval(leaf,-.94f,.22f,1.88f,.6f)
            for(i in 0..3) {
                val x=-.69f+i*.46f
                val y=if(i%2==0) -.36f else -.67f
                line(darkLeaf,x,.55f,x,y,.08f)
                for(j in 0..4) {
                    val a=j*6.2831853f/5f
                    dot(if(i%2==0) ivory else roof,x+kotlin.math.cos(a)*.19f,y+kotlin.math.sin(a)*.19f,.13f)
                }
                dot(wood,x,y,.09f)
            }
        }
        "trail-gate" -> {
            line(darkWood,-.8f,.8f,-.8f,-.73f,.24f)
            line(darkWood,.8f,.8f,.8f,-.73f,.24f)
            line(wood,-.62f,-.42f,.62f,-.42f,.2f)
            line(wood,-.62f,.38f,.62f,.38f,.2f)
            line(wood,-.62f,.38f,.62f,-.42f,.13f)
            line(ivory,-.78f,-.65f,-.78f,-.43f,.075f)
            line(ivory,.82f,-.65f,.82f,-.43f,.075f)
        }
        "hollow-stump" -> {
            rect(wood,-.61f,-.44f,1.22f,1.05f)
            oval(darkWood,-.7f,.36f,1.4f,.46f)
            oval(ivory,-.65f,-.7f,1.3f,.65f)
            oval(darkWood,-.35f,-.55f,.7f,.35f)
            line(darkWood,-.43f,.06f,-.43f,.48f,.1f)
            line(darkWood,.39f,-.05f,.39f,.39f,.075f)
            oval(Color(0xFFB7A077),-.57f,-.62f,.22f,.13f)
        }
        "water-wheel" -> {
            ring(darkWood,0f,0f,.8f,.22f)
            for(i in 0..7) {
                val a=i*6.2831853f/8f
                line(wood,0f,0f,kotlin.math.cos(a)*.78f,kotlin.math.sin(a)*.78f,.14f)
            }
            dot(darkWood,0f,0f,.18f)
            ring(ivory,0f,0f,.67f,.055f)
            dot(ivory,0f,0f,.075f)
            line(water,-.96f,.92f,.96f,.92f,.12f)
        }
    }
}
