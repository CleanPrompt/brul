package com.example.brulscherm

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.brulscherm.ui.theme.BrulGeel
import com.example.brulscherm.ui.theme.BrulTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // witte icoontjes bovenin, want de top bar is zwart
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContent {
            BrulTheme {
                // eerst de intro, als die klaar is het startscherm
                var introKlaar by remember { mutableStateOf(false) }
                if (introKlaar) {
                    BrulScherm()
                } else {
                    BrulIntro(onKlaar = { introKlaar = true })
                }
            }
        }
    }
}

@Composable
fun BrulScherm() {
    Scaffold(
        topBar = { BrulTopBar() }
    ) { binnenPadding ->
        // box = dingen op elkaar, de leeuw achteraan en de rest eroverheen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(binnenPadding)
        ) {
            // halve leeuw rechtsonder in de hoek, alleen voor de sier dus geen beschrijving
            Image(
                painter = painterResource(R.drawable.brul_achtergrond),
                contentDescription = null,
                modifier = Modifier.align(Alignment.BottomEnd)
            )

            // alles onder elkaar
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // de leeuw in een zwart rondje
                Image(
                    painter = painterResource(R.drawable.brul_leeuw),
                    contentDescription = "Brul leeuw",
                    modifier = Modifier
                        .size(150.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )

                Text(
                    text = "Welkom bij Brul",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                // 3 keer hetzelfde blok, met andere tekst
                BrulBlok(titel = "Melden", tekst = "Kapotte lantaarnpaal of pekkige zwerver die met z'n klauwtjes in de prullenbak hangt? Maak een melding met een foto.")
                BrulBlok(titel = "Stemmen", tekst = "Stem op meldingen van anderen.")
                BrulBlok(titel = "Volgen", tekst = "Zie wat er met jouw melding gebeurt.")
            }
        }
    }
}

// 1 geel blok met een titel en een tekst eronder
@Composable
fun BrulBlok(titel: String, tekst: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(BrulGeel)
            .padding(16.dp)
    ) {
        Text(text = titel, fontWeight = FontWeight.Bold)
        Text(text = tekst)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrulTopBar() {
    CenterAlignedTopAppBar(
        title = { Text("BRUL", fontWeight = FontWeight.Bold) },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

@Preview(showBackground = true)
@Composable
fun BrulSchermPreview() {
    BrulTheme {
        BrulScherm()
    }
}
