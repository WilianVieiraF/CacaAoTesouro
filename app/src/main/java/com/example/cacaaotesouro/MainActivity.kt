package com.example.cacaaotesouro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController


object PirateColors {
    val OceanDeep  = Color(0xFF060E1A)
    val OceanMid   = Color(0xFF0D2137)
    val Gold       = Color(0xFFD4A017)
    val GoldLight  = Color(0xFFF0C040)
    val Rope       = Color(0xFFA07840)
    val FoamWhite  = Color(0xFFE8DEC8)
    val SeaGreen   = Color(0xFF1A6B5A)
    val Danger     = Color(0xFFB22222)
}

// ═══════════════════════════════════════════════════════
//  ROTAS
// ═══════════════════════════════════════════════════════
object Rotas {
    const val HOME    = "home"
    const val PISTA   = "pista/{numero}"
    const val TESOURO = "tesouro"
    fun pista(n: Int) = "pista/$n"
}

// ═══════════════════════════════════════════════════════
//  PISTAS — cada tela mostra UMA dica sobre o mesmo filme.
//  O jogador SÓ responde na tela final (TesouroScreen).
// ═══════════════════════════════════════════════════════
data class Pista(
    val emoji: String,
    val titulo: String,
    val dica: String
)

val pistas = listOf(

    Pista(
        emoji = "⚓",
        titulo = "Pista 1 — O Cenário",
        dica = "A história se passa em alto mar, entre ilhas " +
                "tropicais, portos escuros e batalhas navais " +
                "no século XVIII."
    ),

    Pista(
        emoji = "🦜",
        titulo = "Pista 2 — O Personagem",
        dica = "O protagonista é um capitão excêntrico com " +
                "chapéu de três pontas, trança na barba e uma " +
                "bússola que não aponta para o norte."
    ),

    Pista(
        emoji = "💀",
        titulo = "Pista 3 — A Maldição",
        dica = "Uma tripulação amaldiçoada navega num galeão " +
                "fantasma. Ao luar, eles se revelam esqueletos — " +
                "nem vivos, nem mortos."
    )
)

// Única resposta correta do jogo (minúscula, sem acento)
const val RESPOSTA_CORRETA = "piratas do caribe"

// ═══════════════════════════════════════════════════════
//  MAIN ACTIVITY
// ═══════════════════════════════════════════════════════
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(color = PirateColors.OceanDeep) {
                AppNavigation()
            }
        }
    }
}

// ═══════════════════════════════════════════════════════
//  NAVEGAÇÃO
// ═══════════════════════════════════════════════════════
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Rotas.HOME,
        enterTransition = {
            slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(400)) +
                    fadeIn(tween(400))
        },
        exitTransition = {
            slideOutHorizontally(targetOffsetX = { -it / 3 }, animationSpec = tween(400)) +
                    fadeOut(tween(400))
        },
        popEnterTransition = {
            slideInHorizontally(initialOffsetX = { -it / 3 }, animationSpec = tween(400)) +
                    fadeIn(tween(400))
        },
        popExitTransition = {
            slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(400)) +
                    fadeOut(tween(400))
        }
    ) {
        composable(Rotas.HOME)  { HomeScreen(navController) }
        composable(Rotas.PISTA) { back ->
            val numero = back.arguments?.getString("numero")?.toIntOrNull() ?: 1
            PistaScreen(navController, numero)
        }
        composable(Rotas.TESOURO) { TesouroScreen(navController) }
    }
}

// ═══════════════════════════════════════════════════════
//  COMPONENTES REUTILIZÁVEIS
// ═══════════════════════════════════════════════════════

@Composable
fun PirateBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF060E1A), PirateColors.OceanDeep, Color(0xFF0B1F35))
                )
            ),
        content = content
    )
}

@Composable
fun PirateCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(PirateColors.OceanMid)
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    listOf(PirateColors.Gold, PirateColors.Rope, PirateColors.Gold)
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(20.dp),
        content = content
    )
}

@Composable
fun PirateButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PirateColors.Gold,
            contentColor   = PirateColors.OceanDeep
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
    ) {
        Text(text, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, letterSpacing = 0.5.sp)
    }
}

@Composable
fun PirateOutlinedButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = PirateColors.Rope),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, PirateColors.Rope.copy(alpha = 0.7f))
    ) {
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

// ═══════════════════════════════════════════════════════
//  TELA HOME
// ═══════════════════════════════════════════════════════
@Composable
fun HomeScreen(navController: NavController) {

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val infiniteTransition = rememberInfiniteTransition(label = "skull")
    val rotation by infiniteTransition.animateFloat(
        initialValue = -6f, targetValue = 6f, label = "rot",
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )

    PirateBackground {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(800)) + slideInVertically(
                initialOffsetY = { it / 4 }, animationSpec = tween(800)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text("☠️", fontSize = 96.sp, modifier = Modifier.rotate(rotation))

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "CAÇA AO TESOURO",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PirateColors.GoldLight,
                    letterSpacing = 3.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "dos Sete Mares",
                    fontSize = 16.sp,
                    color = PirateColors.Rope,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(Modifier.height(28.dp))

                PirateCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "🗺️  Você receberá 3 pistas sobre um famoso filme.",
                        color = PirateColors.FoamWhite, fontSize = 14.sp, lineHeight = 22.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "🏴‍☠️  Leia cada pista com atenção.",
                        color = PirateColors.FoamWhite, fontSize = 14.sp, lineHeight = 22.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "💀  Na última tela, descubra o nome do filme!",
                        color = PirateColors.FoamWhite, fontSize = 14.sp, lineHeight = 22.sp
                    )
                }

                Spacer(Modifier.height(36.dp))

                PirateButton(
                    text = "⚓  ZARPAR AGORA",
                    onClick = { navController.navigate(Rotas.pista(1)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════
//  TELA DE PISTA
//  Mostra a dica da vez. Sem campo de resposta —
//  o jogador apenas lê e avança.
// ═══════════════════════════════════════════════════════
@Composable
fun PistaScreen(navController: NavController, numero: Int) {

    val pista = pistas.getOrNull(numero - 1) ?: return

    PirateBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(12.dp))

            // ── Barra de progresso ──────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(pistas.size) { i ->
                    val cor = when {
                        i + 1 < numero  -> PirateColors.Gold
                        i + 1 == numero -> PirateColors.GoldLight
                        else            -> PirateColors.OceanMid
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(cor)
                            .border(0.5.dp, PirateColors.Rope.copy(alpha = 0.3f), RoundedCornerShape(50))
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Pista $numero de ${pistas.size}  •  Leia e avance",
                fontSize = 12.sp,
                color = PirateColors.Rope,
                letterSpacing = 1.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(40.dp))

            // ── Emoji e título ──────────────────────────
            Text(pista.emoji, fontSize = 64.sp)

            Spacer(Modifier.height(12.dp))

            Text(
                text = pista.titulo,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = PirateColors.GoldLight,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            // ── Card com a dica ─────────────────────────
            PirateCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = pista.dica,
                    color = PirateColors.FoamWhite,
                    fontSize = 17.sp,
                    lineHeight = 28.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Aviso extra na última pista
            if (numero == pistas.size) {
                Spacer(Modifier.height(20.dp))
                PirateCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "🔑  Essa foi a última pista!\nVocê já consegue adivinhar o filme?",
                        color = PirateColors.GoldLight,
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // ── Botões ──────────────────────────────────
            PirateButton(
                text = if (numero < pistas.size) "Próxima Pista →" else "💀  Revelar Resposta!",
                onClick = {
                    if (numero < pistas.size) navController.navigate(Rotas.pista(numero + 1))
                    else navController.navigate(Rotas.TESOURO)
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            PirateOutlinedButton(
                text = "← Voltar",
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))
        }
    }
}

// ═══════════════════════════════════════════════════════
//  TELA DO TESOURO — único lugar com campo de resposta
// ═══════════════════════════════════════════════════════
@Composable
fun TesouroScreen(navController: NavController) {

    var resposta   by remember { mutableStateOf("") }
    var errou      by remember { mutableStateOf(false) }
    var acertou    by remember { mutableStateOf(false) }
    var tentativas by remember { mutableStateOf(0) }

    // Shake visual ao errar
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(errou) {
        if (errou) {
            repeat(3) {
                shakeOffset.animateTo(14f, tween(55))
                shakeOffset.animateTo(-14f, tween(55))
            }
            shakeOffset.animateTo(0f, tween(55))
        }
    }

    // Brilho pulsante
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f, targetValue = 1f, label = "g",
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )

    fun verificar() {
        val normalizada = resposta.trim().lowercase()
            .replace("á","a").replace("ã","a").replace("â","a")
            .replace("é","e").replace("ê","e")
            .replace("í","i").replace("ó","o")
            .replace("õ","o").replace("ô","o").replace("ú","u")
            .replace("ç","c")

        if (normalizada == RESPOSTA_CORRETA) {
            acertou = true
            errou   = false
        } else {
            errou = true
            acertou = false
            tentativas++
        }
    }

    PirateBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(24.dp))

            Text(
                text = if (acertou) "🏆" else "🗝️",
                fontSize = 72.sp,
                modifier = Modifier.alpha(glowAlpha)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = if (acertou) "VOCÊ DESCOBRIU!" else "O DESAFIO FINAL",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PirateColors.GoldLight,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            // ── Recap das 3 pistas ──────────────────────
            PirateCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "📜  Suas pistas:",
                    color = PirateColors.Rope,
                    fontSize = 13.sp,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(10.dp))
                pistas.forEachIndexed { i, p ->
                    Text(
                        text = "${p.emoji}  ${p.dica}",
                        color = PirateColors.FoamWhite.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(bottom = if (i < pistas.size - 1) 10.dp else 0.dp)
                    )
                    if (i < pistas.size - 1) {
                        HorizontalDivider(
                            color = PirateColors.Rope.copy(alpha = 0.2f),
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Campo de resposta (some após acertar) ───
            AnimatedVisibility(visible = !acertou) {
                Column {
                    Text(
                        text = "Qual é o nome do filme?",
                        color = PirateColors.GoldLight,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                    )

                    OutlinedTextField(
                        value = resposta,
                        onValueChange = { resposta = it; errou = false },
                        label = { Text("Nome do filme...", color = PirateColors.Rope.copy(alpha = 0.8f)) },
                        isError = errou,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(x = shakeOffset.value.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor     = PirateColors.FoamWhite,
                            unfocusedTextColor   = PirateColors.FoamWhite,
                            focusedBorderColor   = PirateColors.Gold,
                            unfocusedBorderColor = PirateColors.Rope.copy(alpha = 0.5f),
                            errorBorderColor     = PirateColors.Danger,
                            cursorColor          = PirateColors.GoldLight,
                            focusedLabelColor    = PirateColors.Gold,
                            errorLabelColor      = PirateColors.Danger
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { verificar() })
                    )

                    AnimatedVisibility(visible = errou) {
                        Column {
                            Text(
                                text = "⚠️  Resposta errada! Tente de novo.",
                                color = PirateColors.Danger,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            if (tentativas >= 2) {
                                Text(
                                    text = "💡 Dica: começa com a letra \"P\"...",
                                    color = PirateColors.Gold,
                                    fontSize = 13.sp,
                                    fontStyle = FontStyle.Italic,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ── Revelação ao acertar ────────────────────
            AnimatedVisibility(
                visible = acertou,
                enter = fadeIn(tween(700)) + expandVertically(tween(700))
            ) {
                PirateCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "🏴‍☠️  PIRATAS DO CARIBE",
                        color = PirateColors.GoldLight,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        letterSpacing = 2.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "\"Por que o rum acabou?\"\n— Jack Sparrow",
                        color = PirateColors.FoamWhite.copy(alpha = 0.75f),
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // ── Botões ──────────────────────────────────
            PirateButton(
                text = if (!acertou) "⚓  Confirmar Resposta" else "🔄  Jogar Novamente",
                onClick = {
                    if (!acertou) verificar()
                    else navController.navigate(Rotas.HOME) {
                        popUpTo(Rotas.HOME) { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (!acertou) {
                Spacer(Modifier.height(10.dp))
                PirateOutlinedButton(
                    text = "← Rever as Pistas",
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}