package com.example.brulscherm

import android.media.MediaPlayer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.brulscherm.ui.theme.BrulCreme
import com.example.brulscherm.ui.theme.BrulGeel
import com.example.brulscherm.ui.theme.BrulTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// kleuren die alleen in het logo zitten
private val LogoGoud = Color(0xFFCCC42C)
private val LetterZwart = Color(0xFF231F20)
private val Nacht = Color(0xFF0B0B0B)

// svg tekst omzetten naar een Path waar je mee kan tekenen
private fun maakPad(svg: String): Path = PathParser().parsePathString(svg).toPath()

// een getal tussen a en b, f = 0 geeft a en f = 1 geeft b
private fun tussen(a: Float, b: Float, f: Float): Float = a + (b - a) * f

// geeft 0 voor het begin, 1 na het einde en daartussen een waarde
private fun fase(t: Float, van: Float, tot: Float): Float =
    ((t - van) / (tot - van)).coerceIn(0f, 1f)

// het intro filmpje van brul, 7 seconden, daarna gaat hij naar het startscherm
@Composable
fun BrulIntro(onKlaar: () -> Unit) {
    // de tijd loopt van 0 naar 7 seconden
    val tijd = remember { Animatable(0f) }
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        // het brul geluid, start als de ogen opengaan
        launch {
            delay(200)
            val speler = MediaPlayer.create(context, R.raw.brul_grom)
            speler.setOnCompletionListener { it.release() }
            speler.start()
        }
        tijd.animateTo(7f, animationSpec = tween(durationMillis = 7000, easing = LinearEasing))
        onKlaar()
    }
    BrulIntroBeeld(t = tijd.value)
}

// het logo in het midden zetten, 70% van de breedte (logo is 237 x 336)
private fun DrawScope.inLogo(blok: DrawScope.() -> Unit) {
    val schaal = size.width * 0.7f / 237f
    translate(left = (size.width - 237f * schaal) / 2f, top = (size.height - 336f * schaal) / 2f) {
        scale(scale = schaal, pivot = Offset.Zero) { blok() }
    }
}

// tekent 1 beeld van de intro op tijdstip t (in seconden)
// 3 lagen op elkaar: achtergrond, de leeuw in het licht, en de rest
@Composable
fun BrulIntroBeeld(t: Float) {
    val gezicht = remember { maakPad(BrulLogo.gezicht) }
    val schaduw = remember { maakPad(BrulLogo.schaduw) }
    val manen = remember { maakPad(BrulLogo.manen) }
    val neonRand = remember { maakPad(BrulLogo.neonRand) }
    val kroon = remember { listOf(BrulLogo.kroonWit1, BrulLogo.kroonWit2).map { maakPad(it) } }
    val kroonZwart = remember { maakPad(BrulLogo.kroonZwart) }
    val lettersGeel = remember {
        listOf(BrulLogo.letterGeelB, BrulLogo.letterGeelR, BrulLogo.letterGeelU, BrulLogo.letterGeelL).map { maakPad(it) }
    }
    val letters = remember {
        listOf(BrulLogo.letterB, BrulLogo.letterR, BrulLogo.letterU, BrulLogo.letterL).map { maakPad(it) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // laag 1: achtergrond met gele gloed
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(lerp(Nacht, BrulCreme, fase(t, 3.9f, 4.4f)))
            inLogo { tekenGloed(t) }
        }
        // laag 2: de leeuw, alleen zichtbaar waar het licht schijnt
        // offscreen is nodig zodat het licht alleen deze laag wegpoetst
        Canvas(modifier = Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
            inLogo { tekenKopInLicht(t, gezicht, schaduw, manen) }
        }
        // laag 3: neonlijn, kroon en letters
        Canvas(modifier = Modifier.fillMaxSize()) {
            inLogo {
                tekenNeon(t, neonRand)
                tekenKroon(t, kroon, kroonZwart)
                tekenLetters(t, lettersGeel, letters)
            }
        }
    }
}

// hoe ver het licht open is: eerst een smal ovaal over de ogen, daarna groeit het over de hele kop
private class Licht(val midden: Offset, val rx: Float, val ry: Float)

private fun licht(t: Float): Licht {
    val open = FastOutSlowInEasing.transform(fase(t, 0.6f, 1.0f))
    val groei = FastOutSlowInEasing.transform(fase(t, 1.6f, 2.6f))
    return Licht(
        midden = Offset(118f, tussen(121f, 160f, groei)),
        rx = open * tussen(100f, 260f, groei),
        ry = open * tussen(34f, 320f, groei)
    )
}

// zachte gele gloed om het licht, wordt groter als de kop verschijnt
private fun DrawScope.tekenGloed(t: Float) {
    val open = FastOutSlowInEasing.transform(fase(t, 0.6f, 1.0f))
    val groei = FastOutSlowInEasing.transform(fase(t, 1.6f, 2.6f))
    val midden = Offset(118f, tussen(121f, 160f, groei))
    val rx = open * tussen(100f, 125f, groei)
    val ry = open * tussen(34f, 140f, groei)
    val sterkte = tussen(0.5f, 0.28f, groei) * (1f - fase(t, 3.9f, 4.3f))
    if (rx <= 0f || sterkte <= 0f) return
    val straal = rx * 1.15f
    withTransform({ scale(scaleX = 1f, scaleY = ry / rx, pivot = midden) }) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(BrulGeel.copy(alpha = sterkte), Color.Transparent),
                center = midden,
                radius = straal
            ),
            radius = straal,
            center = midden
        )
    }
}

// stap 1 en 2: ingezoomd op de ogen, dan uitzoomen tot de hele kop
private fun DrawScope.tekenKopInLicht(t: Float, gezicht: Path, schaduw: Path, manen: Path) {
    val l = licht(t)
    if (l.rx <= 0f) return

    // inzoomen op de ogen, tussen 1,6 en 2,6 sec terug naar normaal
    val zoom = tussen(2.6f, 1f, FastOutSlowInEasing.transform(fase(t, 1.6f, 2.6f)))
    scale(scale = zoom, pivot = Offset(118f, 119f)) {
        drawPath(gezicht, BrulGeel)
        drawPath(schaduw, LogoGoud)
        drawPath(manen, Color.Black)
        // witte schittering in beide ogen
        val glans = fase(t, 1.2f, 1.35f) - fase(t, 1.45f, 1.6f)
        if (glans > 0f) {
            tekenSter(Offset(92f, 118f), 7f * glans)
            tekenSter(Offset(144f, 118f), 7f * glans)
        }
    }

    // het licht: in het midden alles zichtbaar, naar de rand zacht weg
    // DstIn = laat alleen de leeuw zien waar de vlek zit
    if (t < 2.6f) {
        withTransform({ scale(scaleX = 1f, scaleY = l.ry / l.rx, pivot = l.midden) }) {
            drawRect(
                brush = Brush.radialGradient(
                    0f to Color.White, 0.7f to Color.White, 1f to Color.Transparent,
                    center = l.midden,
                    radius = l.rx
                ),
                topLeft = Offset(-2000f, -2000f),
                size = Size(4237f, 4336f),
                blendMode = BlendMode.DstIn
            )
        }
    }
}

// een witte ster met 4 punten
private fun DrawScope.tekenSter(c: Offset, r: Float) {
    val k = r * 0.18f
    val ster = Path().apply {
        moveTo(c.x, c.y - r)
        quadraticTo(c.x + k, c.y - k, c.x + r, c.y)
        quadraticTo(c.x + k, c.y + k, c.x, c.y + r)
        quadraticTo(c.x - k, c.y + k, c.x - r, c.y)
        quadraticTo(c.x - k, c.y - k, c.x, c.y - r)
        close()
    }
    drawPath(ster, Color.White)
}

// stap 3: de witte lijn begint onderaan bij de kin en loopt aan beide kanten omhoog
private fun DrawScope.tekenNeon(t: Float, neonRand: Path) {
    val voortgang = fase(t, 2.0f, 3.4f)
    if (voortgang <= 0f) return
    if (voortgang >= 1f) {
        drawPath(neonRand, Color.White)
        return
    }
    val taart = Path().apply {
        moveTo(118f, 150f)
        arcTo(Rect(-200f, -170f, 436f, 470f), 90f - 180f * voortgang, 360f * voortgang, false)
        close()
    }
    clipPath(taart) {
        drawPath(neonRand, Color.White)
    }
}

// stap 4: de kroon zakt erop
private fun DrawScope.tekenKroon(t: Float, kroon: List<Path>, kroonZwart: Path) {
    val zichtbaar = fase(t, 4.0f, 4.4f)
    if (zichtbaar <= 0f) return
    translate(top = -14f * (1f - zichtbaar)) {
        kroon.forEach { drawPath(it, Color.White.copy(alpha = zichtbaar)) }
        drawPath(kroonZwart, Color.Black.copy(alpha = zichtbaar))
    }
}

// stap 5: BRUL letter voor letter
private fun DrawScope.tekenLetters(t: Float, lettersGeel: List<Path>, letters: List<Path>) {
    for (i in letters.indices) {
        val start = 4.5f + i * 0.35f
        val zichtbaar = fase(t, start, start + 0.1f)
        if (zichtbaar > 0f) {
            drawPath(lettersGeel[i], BrulGeel.copy(alpha = zichtbaar))
            drawPath(letters[i], LetterZwart.copy(alpha = zichtbaar))
        }
    }
}

@Preview(widthDp = 360, heightDp = 640, name = "1,3 sec - ogen")
@Composable
fun BrulIntroOgenPreview() {
    BrulTheme { BrulIntroBeeld(t = 1.3f) }
}

@Preview(widthDp = 360, heightDp = 640, name = "1,9 sec - uitzoomen")
@Composable
fun BrulIntroUitzoomPreview() {
    BrulTheme { BrulIntroBeeld(t = 1.9f) }
}

@Preview(widthDp = 360, heightDp = 640, name = "3,0 sec - kop en neon")
@Composable
fun BrulIntroKopPreview() {
    BrulTheme { BrulIntroBeeld(t = 3.0f) }
}

@Preview(widthDp = 360, heightDp = 640, name = "6,5 sec - eindbeeld")
@Composable
fun BrulIntroEindPreview() {
    BrulTheme { BrulIntroBeeld(t = 6.5f) }
}
