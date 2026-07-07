package com.example.biletmoldovamoscova

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.net.URLEncoder

// Numărul WhatsApp al operatorului (administratorului) care primește notificarea
// de fiecare dată când cineva face o rezervare. Format internațional, fără "+".
// 0788 29181 (Moldova) -> 373 78829181
private const val WHATSAPP_ADMIN_NUMBER = "37378829181"

data class Loc(val numar: Int, var ocupat: Boolean = false)

data class Ruta(val nume: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    EcranRezervare()
                }
            }
        }
    }
}

@Composable
fun EcranRezervare() {
    val context = androidx.compose.ui.platform.LocalContext.current

    val rute = listOf(
        Ruta("Chișinău → Moscova"),
        Ruta("Moscova → Chișinău")
    )
    var rutaSelectata by remember { mutableStateOf(rute[0]) }

    // Locurile sunt ținute separat per rută, ca stare în memorie.
    // Pentru persistență reală (repornirea aplicației), se poate adăuga o bază Room.
    val locuriPeRuta = remember {
        mutableStateMapOf(
            rute[0].nume to List(20) { Loc(it + 1) }.toMutableStateList(),
            rute[1].nume to List(20) { Loc(it + 1) }.toMutableStateList()
        )
    }

    var locSelectat by remember { mutableStateOf<Int?>(null) }
    var nume by remember { mutableStateOf("") }
    var telefon by remember { mutableStateOf("") }

    val locuriCurente = locuriPeRuta[rutaSelectata.nume]!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Rezervare bilet",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))

        // --- Selectare rută ---
        Text("Alege ruta:", fontWeight = FontWeight.SemiBold)
        Row(modifier = Modifier.fillMaxWidth()) {
            rute.forEach { ruta ->
                val selectata = ruta == rutaSelectata
                Button(
                    onClick = {
                        rutaSelectata = ruta
                        locSelectat = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectata) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp)
                ) {
                    Text(ruta.nume, fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Alege locul:", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))

        // --- Harta locurilor ---
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.height(220.dp)
        ) {
            items(locuriCurente.size) { index ->
                val loc = locuriCurente[index]
                val culoare = when {
                    loc.ocupat -> Color.Gray
                    loc.numar == locSelectat -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.secondaryContainer
                }
                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .size(56.dp)
                        .background(culoare, RoundedCornerShape(8.dp))
                        .clickable(enabled = !loc.ocupat) {
                            locSelectat = loc.numar
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("${loc.numar}", color = Color.White)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // --- Formular date pasager ---
        OutlinedTextField(
            value = nume,
            onValueChange = { nume = it },
            label = { Text("Nume complet") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = telefon,
            onValueChange = { telefon = it },
            label = { Text("Număr de telefon") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                when {
                    locSelectat == null -> {
                        Toast.makeText(context, "Alege un loc.", Toast.LENGTH_SHORT).show()
                    }
                    nume.isBlank() || telefon.isBlank() -> {
                        Toast.makeText(context, "Completează numele și telefonul.", Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        // Marchează locul ca ocupat
                        val index = locuriCurente.indexOfFirst { it.numar == locSelectat }
                        locuriCurente[index] = locuriCurente[index].copy(ocupat = true)

                        // Construiește mesajul de notificare
                        val mesaj = "Rezervare nouă!\n" +
                                "Ruta: ${rutaSelectata.nume}\n" +
                                "Loc: $locSelectat\n" +
                                "Nume: $nume\n" +
                                "Telefon: $telefon"

                        trimiteNotificareWhatsApp(context, mesaj)

                        Toast.makeText(context, "Rezervare confirmată pentru locul $locSelectat!", Toast.LENGTH_LONG).show()

                        locSelectat = null
                        nume = ""
                        telefon = ""
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Confirmă rezervarea și trimite pe WhatsApp")
        }

        Spacer(Modifier.height(8.dp))
        Text(
            "La confirmare se deschide WhatsApp cu mesajul completat automat către $WHATSAPP_ADMIN_NUMBER. " +
                    "Apasă „Trimite” în WhatsApp pentru finalizare.",
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

/**
 * Deschide WhatsApp către numărul administratorului, cu mesajul rezervării
 * deja completat. Utilizatorul trebuie să apese "Trimite" în WhatsApp,
 * deoarece trimiterea complet automată, silențioasă, necesită WhatsApp
 * Business API (cont Meta/Twilio aprobat) și un server propriu.
 */
fun trimiteNotificareWhatsApp(context: android.content.Context, mesaj: String) {
    val mesajEncodat = URLEncoder.encode(mesaj, "UTF-8")
    val uri = Uri.parse("https://wa.me/$WHATSAPP_ADMIN_NUMBER?text=$mesajEncodat")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "WhatsApp nu este instalat pe acest dispozitiv.", Toast.LENGTH_LONG).show()
    }
}
