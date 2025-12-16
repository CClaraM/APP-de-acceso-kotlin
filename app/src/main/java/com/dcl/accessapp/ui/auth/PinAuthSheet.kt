package com.dcl.accessapp.ui.auth

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dcl.accessapp.util.formatTSTForDisplay
import com.dcl.accessapp.util.sanitizeTST
import com.dcl.accessapp.data.secure.SecureStorage
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange

@Composable
fun PinAuthSheet(
    onSuccess: () -> Unit,
    onCancel: () -> Unit
) {
    var pinValue by remember {
        mutableStateOf(TextFieldValue(""))
    }
    val context = LocalContext.current
    val storedTST = SecureStorage.getTST_pin(context) ?: ""

    var pinInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }

    val formatted = formatTSTForDisplay(pinInput)
    val sanitizedInput = sanitizeTST(pinInput)
    val sanitizedStored = sanitizeTST(storedTST)

    val sanitized = pinValue.text.replace("-", "")
    val pinReady = sanitized.length == 12

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(Color(0xAA000000)),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface
    ) {

        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Validar PIN",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Ingrese el código de autorización",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = pinValue,
                onValueChange = { new ->

                    val oldFormatted = pinValue.text

                    val clean = new.text.replace("-", "").take(12).uppercase()

                    val formatted = buildString {
                        clean.forEachIndexed { index, c ->
                            append(c)
                            if (index == 3 || index == 7) append('-')
                        }
                    }

                    val autoInsertedHyphen =
                        formatted.length > oldFormatted.length

                    val newCursor = if (autoInsertedHyphen) {
                        formatted.length // cursor después del guión
                    } else {
                        new.selection.start.coerceAtMost(formatted.length)
                    }

                    pinValue = TextFieldValue(
                        text = formatted,
                        selection = TextRange(newCursor)
                    )
                },

                textStyle = LocalTextStyle.current.copy(
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center
                ),

                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Ascii
                ),
                modifier = Modifier.fillMaxWidth()
            )



            AnimatedVisibility(errorText.isNotEmpty()) {
                Text(
                    text = errorText,
                    color = Color.Red,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                Button(
                    onClick = {
                        val storedSanitized = SecureStorage.getTST_pin(context)!!.replace("-", "")

                        if (sanitized == storedSanitized) {
                            Toast.makeText(context, "Autorizado", Toast.LENGTH_SHORT).show()
                            onSuccess()
                        } else {
                            errorText = "PIN incorrecto"
                        }
                    },
                    enabled = pinReady
                ) {
                    Text("Validar")
                }

            }
        }
    }
}
