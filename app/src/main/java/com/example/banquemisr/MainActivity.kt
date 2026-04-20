package com.example.banquemisr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banquemisr.ui.theme.BanqueMisrTheme
import com.example.banquemisr.ui.theme.Red
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.text.ClickableText
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import android.content.Context
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val PREFS_NAME = "settings"
        val KEY_LANG = "lang"

        val prefs = getSharedPreferences(PREFS_NAME, 0)
        val savedLang = prefs.getString(KEY_LANG, "en") ?: "en"

        val locale = LocaleListCompat.forLanguageTags(savedLang)
        AppCompatDelegate.setApplicationLocales(locale)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BanqueMisrTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BanqueMisr(Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun BanqueMisr(modifier: Modifier = Modifier) {
    var userField by rememberSaveable { mutableStateOf("") }
    var passField by rememberSaveable { mutableStateOf("") }
    var passVisibility by rememberSaveable { mutableStateOf(false) }
    val enabled = (userField != "" && passField != "")

    val context =LocalContext.current
    val prefs = context.getSharedPreferences("settings", 0)

    val currentLang = androidx.appcompat.app.AppCompatDelegate
        .getApplicationLocales()
        .toLanguageTags()

    val isArabic = currentLang.contains("ar")

    val annotatedText = buildAnnotatedString {

        append(stringResource(R.string.need_help) + " ")

        pushStringAnnotation(
            tag = "URL",
            annotation = "https://www.banquemisr.com"
        )

        withStyle(
            style = SpanStyle(
                color = Red,
                textDecoration = TextDecoration.Underline,
                fontWeight = FontWeight.Bold
            )
        ) {
            append(stringResource(R.string.contact_us))
        }

        pop()
    }
    Column(
        modifier = modifier
            .padding(horizontal = 20.dp)
            .fillMaxSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 64.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.bm_icon),
                contentDescription = "Banque Misr icon",
                modifier = Modifier
                    .size(80.dp)
            )
            Text(
                "العربية",
                color = Red,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.clickable {

                    Log.d("LANG_TEST", "CLICKED LANGUAGE BUTTON")

                    val newLang = if (isArabic) "en" else "ar"

                    Log.d("LANG_TEST", "NEW LANG = $newLang")

                    val locale = LocaleListCompat.forLanguageTags(newLang)

                    AppCompatDelegate.setApplicationLocales(locale)

                    Log.d("LANG_TEST", "LOCALE SET DONE")
                    AppCompatDelegate.setApplicationLocales(locale)

                    prefs.edit().putString("lang", newLang).apply()
                }
            )

        }

        OutlinedTextField(
            value = userField,
            onValueChange = {
                userField = it
            },
            label = { Text(stringResource(R.string.username)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        )
        OutlinedTextField(
            value = passField,
            onValueChange = {
                passField = it
            },
            label = { Text(stringResource(R.string.password)) },

            visualTransformation = if (passVisibility)
                VisualTransformation.None
            else
                PasswordVisualTransformation(),

            trailingIcon = {
                val icon = if (passVisibility)
                    Icons.Default.Visibility
                else
                    Icons.Default.VisibilityOff

                IconButton(onClick = {
                    passVisibility = !passVisibility
                }) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "toggle"
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        )
        Text(
            text = stringResource(R.string.forgot),
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.padding(top = 20.dp)

        )

        Button(
            onClick = {},
            enabled = enabled,
            colors = ButtonDefaults.buttonColors(containerColor = Red),
            shape = RoundedCornerShape(size = 10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp)
                .height(60.dp)

        ) {
            Text(stringResource(R.string.login))
        }
        ClickableText(
            text = annotatedText,
            modifier = Modifier.padding(top = 10.dp),
            onClick = { offset ->

                annotatedText
                    .getStringAnnotations("URL", offset, offset)
                    .firstOrNull()
                    ?.let {

                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(it.item)
                        )

                        context.startActivity(intent)
                    }
            }
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .padding(top = 70.dp, start = 10.dp)
        ) {
            ShowImage(R.drawable.our_products, stringResource(R.string.products))
            ShowImage(R.drawable.exchange_rate, stringResource(R.string.exchange))
            ShowImage(R.drawable.security_tips, stringResource(R.string.security))
            ShowImage(R.drawable.nearest_branch_or_atm, stringResource(R.string.nearest))
        }
    }
}
@Composable
fun ShowImage(imgRes: Int ,string : String ) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = imgRes),
            contentDescription = string,
            modifier = Modifier
                .padding(start = 5.dp)
                .size(80.dp)

        )
        Text(
            text = string,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
private fun BanqueMisrPreview() {
      BanqueMisr()
}