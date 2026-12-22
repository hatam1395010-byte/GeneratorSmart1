
package ir.hatem.generatorsmart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF101827)
private val Panel = Color(0xFF1E293B)
private val Blue = Color(0xFF60A5FA)
private val Green = Color(0xFF4ADE80)
private val Amber = Color(0xFFFBBF24)
private val Muted = Color(0xFFB7C4D6)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GeneratorApp { callback ->
                authenticate(callback)
            }
        }
    }

    private fun authenticate(onResult: (Boolean, String) -> Unit) {
        val manager = BiometricManager.from(this)

        val authenticators =
            BiometricManager.Authenticators.BIOMETRIC_WEAK

        if (manager.canAuthenticate(authenticators) !=
            BiometricManager.BIOMETRIC_SUCCESS
        ) {
            onResult(false, "اثر انگشت روی گوشی تنظیم نشده است.")
            return
        }

        val executor = ContextCompat.getMainExecutor(this)

        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {

                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult
                ) {
                    onResult(true, "ورود موفق")
                }

                override fun onAuthenticationError(
                    errorCode: Int,
                    errString: CharSequence
                ) {
                    onResult(false, errString.toString())
                }

                override fun onAuthenticationFailed() {
                    onResult(false, "اثر انگشت شناسایی نشد.")
                }
            }
        )

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("ورود به ژنراتور هوشمند")
            .setSubtitle("اثر انگشت خود را تأیید کنید")
            .setNegativeButtonText("انصراف")
            .build()

        prompt.authenticate(info)
    }
}

@Composable
fun GeneratorApp(
    onBiometricRequest: ((Boolean, String) -> Unit) -> Unit
) {
    var entered by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var page by remember { mutableStateOf("خانه") }
    var autoMode by remember { mutableStateOf(true) }
    var fuelWarning by remember { mutableStateOf(2f) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Blue,
            secondary = Green,
            background = Navy,
            surface = Panel
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Navy
        ) {
            if (!entered) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.Bolt,
                        null,
                        tint = Blue,
                        modifier = Modifier.size(72.dp)
                    )

                    Spacer(Modifier.height(18.dp))

                    Text(
                        "ژنراتور هوشمند",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        "سامانه مدیریت و کنترل موتور برق",
                        color = Muted
                    )

                    Spacer(Modifier.height(42.dp))

                    Icon(
                        Icons.Default.Fingerprint,
                        null,
                        tint = Blue,
                        modifier = Modifier.size(76.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "برای ورود، اثر انگشت خود را تأیید کنید",
                        color = Color.White
                    )

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            onBiometricRequest { ok, msg ->
                                if (ok) {
                                    entered = true
                                    message = ""
                                } else {
                                    message = msg
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Default.Fingerprint, null)
                        Spacer(Modifier.width(8.dp))
                        Text("ورود با اثر انگشت")
                    }

                    if (message.isNotBlank()) {
                        Text(
                            message,
                            color = Amber,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }

                    Spacer(Modifier.height(38.dp))

                    Text(
                        "طراح نرم‌افزار: حاتم",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }

            } else {

                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    Text("خوش آمدید", color = Green, fontSize = 16.sp)

                    Text(
                        "به ژنراتور هوشمند",
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text("پنل مدیریت ژنراتور", color = Muted)

                    Spacer(Modifier.height(20.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoCard(
                            "میزان بنزین",
                            "۳۰ لیتر",
                            "۱۰۰٪",
                            Icons.Default.LocalGasStation,
                            Modifier.weight(1f)
                        )

                        InfoCard(
                            "وضعیت موتور",
                            "خاموش",
                            "نمایشی",
                            Icons.Default.Bolt,
                            Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Panel
                        )
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "حالت کارکرد",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("دستی", color = Muted)
                                Spacer(Modifier.width(8.dp))

                                Switch(
                                    checked = autoMode,
                                    onCheckedChange = { autoMode = it }
                                )

                                Spacer(Modifier.width(8.dp))

                                Text(
                                    if (autoMode) "خودکار" else "دستی",
                                    color = Blue
                                )
                            }

                            Text(
                                "کنترل‌ها در این نسخه نمایشی هستند و به ژنراتور فرمان نمی‌دهند.",
                                color = Amber,
                                fontSize = 12.sp
                            )

                            Spacer(Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {},
                                    enabled = false,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("روشن موتور")
                                }

                                OutlinedButton(
                                    onClick = {},
                                    enabled = false,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("خاموش موتور")
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {},
                                    enabled = false,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("وصل بار")
                                }

                                OutlinedButton(
                                    onClick = {},
                                    enabled = false,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("قطع بار")
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Panel
                        )
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "تنظیمات مدیر",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            Text("ظرفیت مخزن: ۳۰ لیتر", color = Muted)

                            Text(
                                "آستانه هشدار سوخت: ${fuelWarning.toInt()} لیتر",
                                color = Muted
                            )

                            Slider(
                                value = fuelWarning,
                                onValueChange = { fuelWarning = it },
                                valueRange = 1f..10f
                            )

                            Text(
                                "ارتباطات برنامه‌ریزی‌شده: Wi-Fi، 4G و پیامک",
                                color = Muted
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { page = "گزارش‌ها" },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.History, null)
                            Text("گزارش‌ها")
                        }

                        OutlinedButton(
                            onClick = { page = "تنظیمات" },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Settings, null)
                            Text("تنظیمات")
                        }
                    }

                    if (page != "خانه") {
                        Text(
                            if (page == "گزارش‌ها")
                                "هنوز گزارشی ثبت نشده است."
                            else
                                "تنظیمات ارتباط و کاربران در نسخه بعدی تکمیل می‌شود.",
                            color = Muted,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }

                    TextButton(
                        onClick = { entered = false }
                    ) {
                        Text("خروج از برنامه")
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Icon(icon, null, tint = Amber)
            Spacer(Modifier.height(8.dp))
            Text(title, color = Muted, fontSize = 12.sp)
            Text(
                value,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}
