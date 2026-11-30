package com.example.evofit

import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val EvoBgDark = Color(0xFF0B0E14)
val EvoSurfaceDark = Color(0xFF171D27)
val EvoCyan = Color(0xFF50E6F2)
val EvoGreen = Color(0xFF00E88F)
val EvoPurple = Color(0xFF9060E8)
val EvoWhite = Color(0xFFFFFFFF)
val EvoGrayLight = Color(0xFFA0A5B0)

data class EjercicioCatalogo(
    val nombre: String,
    val grupoMuscular: String,
    val diaAsignado: String,
    val instruccion: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EvoFitApp()
        }
    }
}

@Composable
fun EvoFitApp() {
    val context = LocalContext.current
    var pantallaActual by remember { mutableStateOf("login") }
    var usuarioActual by remember { mutableStateOf("Atleta EvoFit") }
    var temaSeleccionado by remember { mutableStateOf("Modo Oscuro Cyber") }

    var rutinasRealizadas by remember { mutableStateOf(2) }
    var diasCompletados by remember { mutableStateOf(2) }
    var semanasCompletadas by remember { mutableStateOf(1) }
    var diaEntrenamientoActual by remember { mutableStateOf("Dia 1: Tren Superior & Core") }
    var fotoUsuario by remember { mutableStateOf<ImageBitmap?>(null) }

    val esModoClaro = temaSeleccionado == "Modo Claro Profesional"
    val fondoModifier = when (temaSeleccionado) {
        "Modo Claro Profesional" -> Modifier.background(Color(0xFFF4F6F9))
        "Modo Degradado Cosmico" -> Modifier.background(
            Brush.verticalGradient(listOf(Color(0xFF0B0E14), Color(0xFF23163D)))
        )
        else -> Modifier.background(EvoBgDark)
    }

    val colorTextoPrincipal = if (esModoClaro) Color(0xFF0B0E14) else EvoWhite
    val colorTarjeta = if (esModoClaro) Color(0xFFE2E8F0) else EvoSurfaceDark

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = fondoModifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            when (pantallaActual) {
                "login" -> PantallaLogin(
                    colorTarjeta = colorTarjeta,
                    colorTexto = colorTextoPrincipal,
                    onAutenticar = { nombreIngresado: String, esRegistro: Boolean ->
                        if (nombreIngresado.isNotBlank()) {
                            usuarioActual = nombreIngresado.trim()
                        }
                        val msg = if (esRegistro) {
                            "Cuenta registrada para $usuarioActual"
                        } else {
                            "Bienvenido, $usuarioActual"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        pantallaActual = "principal"
                    }
                )

                "principal" -> PantallaPrincipal(
                    usuario = usuarioActual,
                    rutinasRealizadas = rutinasRealizadas,
                    diasCompletados = diasCompletados,
                    semanasCompletadas = semanasCompletadas,
                    diaSeleccionado = diaEntrenamientoActual,
                    fotoUsuario = fotoUsuario,
                    onSeleccionarDia = { nuevoDia: String -> diaEntrenamientoActual = nuevoDia },
                    colorTarjeta = colorTarjeta,
                    colorTexto = colorTextoPrincipal,
                    onNavegar = { destino: String -> pantallaActual = destino }
                )

                "rutina" -> PantallaRutinaActiva(
                    diaTitulo = diaEntrenamientoActual,
                    colorTarjeta = colorTarjeta,
                    colorTexto = colorTextoPrincipal,
                    onFinalizar = {
                        rutinasRealizadas += 1
                        diasCompletados += 1
                        if (diasCompletados % 7 == 0) {
                            semanasCompletadas += 1
                        }
                        Toast.makeText(
                            context,
                            "¡Entrenamiento guardado con exito! 💪",
                            Toast.LENGTH_SHORT
                        ).show()
                        pantallaActual = "principal"
                    }
                )

                "biblioteca" -> PantallaBiblioteca(
                    colorTarjeta = colorTarjeta,
                    colorTexto = colorTextoPrincipal,
                    onRegresar = { pantallaActual = "principal" }
                )

                "perfil" -> PantallaPerfil(
                    usuario = usuarioActual,
                    rutinasRealizadas = rutinasRealizadas,
                    diasCompletados = diasCompletados,
                    semanasCompletadas = semanasCompletadas,
                    fotoUsuario = fotoUsuario,
                    onCambiarFoto = { nuevaFoto: ImageBitmap -> fotoUsuario = nuevaFoto },
                    colorTarjeta = colorTarjeta,
                    colorTexto = colorTextoPrincipal,
                    onRegresar = { pantallaActual = "principal" }
                )

                "ajustes" -> PantallaAjustes(
                    colorTarjeta = colorTarjeta,
                    colorTexto = colorTextoPrincipal,
                    onRegresar = { pantallaActual = "principal" }
                )

                "tema" -> PantallaPersonalizacion(
                    temaActual = temaSeleccionado,
                    colorTarjeta = colorTarjeta,
                    colorTexto = colorTextoPrincipal,
                    onCambiarTema = { nuevoTema: String -> temaSeleccionado = nuevoTema },
                    onRegresar = { pantallaActual = "principal" }
                )
            }
        }
    }
}

@Composable
fun PantallaLogin(
    colorTarjeta: Color,
    colorTexto: Color,
    onAutenticar: (String, Boolean) -> Unit
) {
    var modoRegistro by remember { mutableStateOf(false) }
    var usuario by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("EVOFIT", color = EvoCyan, fontSize = 38.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Tu plataforma de entrenamiento inteligente", color = colorTexto, fontSize = 14.sp)
        Spacer(Modifier.height(28.dp))

        TextField(
            value = usuario,
            onValueChange = { usuario = it },
            placeholder = { Text("Correo o Usuario", color = EvoGrayLight) },
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = colorTarjeta,
                unfocusedContainerColor = colorTarjeta,
                focusedTextColor = colorTexto,
                unfocusedTextColor = colorTexto,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))

        TextField(
            value = password,
            onValueChange = { password = it },
            placeholder = { Text("Contraseña", color = EvoGrayLight) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = colorTarjeta,
                unfocusedContainerColor = colorTarjeta,
                focusedTextColor = colorTexto,
                unfocusedTextColor = colorTexto,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                if (usuario.isBlank() || password.isBlank()) {
                    Toast.makeText(context, "Ingresa tu usuario y contraseña", Toast.LENGTH_SHORT).show()
                } else {
                    onAutenticar(usuario, modoRegistro)
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = EvoGreen),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = if (modoRegistro) "Registrarse" else "Comenzar",
                color = EvoBgDark,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = if (modoRegistro) "¿Ya tienes cuenta? Inicia sesión" else "¿No tienes cuenta? Regístrate aquí",
            color = EvoCyan,
            fontSize = 13.sp,
            modifier = Modifier
                .clickable { modoRegistro = !modoRegistro }
                .padding(8.dp)
        )
    }
}

@Composable
fun PantallaPrincipal(
    usuario: String,
    rutinasRealizadas: Int,
    diasCompletados: Int,
    semanasCompletadas: Int,
    diaSeleccionado: String,
    fotoUsuario: ImageBitmap?,
    onSeleccionarDia: (String) -> Unit,
    colorTarjeta: Color,
    colorTexto: Color,
    onNavegar: (String) -> Unit
) {
    var menuAbierto by remember { mutableStateOf(false) }
    var busqueda by remember { mutableStateOf("") }
    var nuevaRutinaNombre by remember { mutableStateOf("") }
    val rutinasPersonalizadas = remember { mutableStateListOf<String>() }
    val diasOrganizacion = listOf(
        "Dia 1: Tren Superior & Core",
        "Dia 2: Pierna & Glúteo",
        "Dia 3: Empuje / Tracción"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colorTarjeta, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box {
                IconButton(onClick = { menuAbierto = true }) {
                    Text("☰", color = colorTexto, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                DropdownMenu(
                    expanded = menuAbierto,
                    onDismissRequest = { menuAbierto = false },
                    containerColor = EvoSurfaceDark
                ) {
                    DropdownMenuItem(
                        text = { Text("Ajustes de la App", color = EvoWhite) },
                        onClick = { menuAbierto = false; onNavegar("ajustes") }
                    )
                    DropdownMenuItem(
                        text = { Text("Personalizacion del Tema", color = EvoWhite) },
                        onClick = { menuAbierto = false; onNavegar("tema") }
                    )
                    DropdownMenuItem(
                        text = { Text("Cerrar Sesión", color = EvoCyan) },
                        onClick = { menuAbierto = false; onNavegar("login") }
                    )
                }
            }

            Text("EVOFIT", color = EvoCyan, fontSize = 22.sp, fontWeight = FontWeight.Bold)

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(EvoWhite)
                    .clickable { onNavegar("perfil") },
                contentAlignment = Alignment.Center
            ) {
                if (fotoUsuario != null) {
                    Image(
                        bitmap = fotoUsuario,
                        contentDescription = "Foto de perfil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text("👤", color = EvoBgDark, fontSize = 20.sp)
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("Hola, $usuario 🔥", color = colorTexto, fontSize = 16.sp)
        Spacer(Modifier.height(4.dp))
        Text("¿Que entrenamos hoy?", color = colorTexto, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))

        TextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            placeholder = { Text("🔍 Buscar rutinas, ejercicios...", color = EvoGrayLight) },
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = colorTarjeta,
                unfocusedContainerColor = colorTarjeta,
                focusedTextColor = colorTexto,
                unfocusedTextColor = colorTexto,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(18.dp))
        Text("Seguimiento Básico", color = colorTexto, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TarjetaMetrica("Rutinas", "$rutinasRealizadas", EvoGreen, colorTarjeta, colorTexto, Modifier.weight(1f))
            TarjetaMetrica("Días", "$diasCompletados", EvoCyan, colorTarjeta, colorTexto, Modifier.weight(1f))
            TarjetaMetrica("Semanas", "$semanasCompletadas", EvoPurple, colorTarjeta, colorTexto, Modifier.weight(1f))
        }

        Spacer(Modifier.height(18.dp))
        Text("Organización del Entrenamiento", color = colorTexto, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))

        val todasLasRutinas = diasOrganizacion + rutinasPersonalizadas
        todasLasRutinas
            .filter { busqueda.isBlank() || it.contains(busqueda, ignoreCase = true) }
            .forEach { dia ->
                val seleccionado = dia == diaSeleccionado
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(
                            if (seleccionado) EvoSurfaceDark else colorTarjeta,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onSeleccionarDia(dia) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = dia,
                        color = if (seleccionado) EvoCyan else colorTexto,
                        fontSize = 14.sp,
                        fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal
                    )
                    if (seleccionado) {
                        Text("Activo", color = EvoGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = nuevaRutinaNombre,
                onValueChange = { nuevaRutinaNombre = it },
                placeholder = { Text("Nueva rutina personalizada...", color = EvoGrayLight) },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = colorTarjeta,
                    unfocusedContainerColor = colorTarjeta,
                    focusedTextColor = colorTexto,
                    unfocusedTextColor = colorTexto,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val limpia = nuevaRutinaNombre.trim()
                    if (limpia.isNotEmpty()) {
                        val numeroDia = diasOrganizacion.size + rutinasPersonalizadas.size + 1
                        val nuevaRutina = "Dia $numeroDia: $limpia"
                        rutinasPersonalizadas.add(nuevaRutina)
                        onSeleccionarDia(nuevaRutina)
                        nuevaRutinaNombre = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EvoPurple),
                shape = RoundedCornerShape(22.dp)
            ) {
                Text("Agregar", color = EvoWhite, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("Modulos de Entrenamiento", color = colorTexto, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(colorTarjeta, RoundedCornerShape(8.dp))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🏋️", fontSize = 36.sp)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onNavegar("rutina") },
                    colors = ButtonDefaults.buttonColors(containerColor = EvoGreen),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Rutinas", color = EvoBgDark, fontWeight = FontWeight.Bold)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(colorTarjeta, RoundedCornerShape(8.dp))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("💪", fontSize = 36.sp)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onNavegar("biblioteca") },
                    colors = ButtonDefaults.buttonColors(containerColor = EvoCyan),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ejercicios", color = EvoBgDark, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TarjetaMetrica(
    etiqueta: String,
    valor: String,
    colorValor: Color,
    colorTarjeta: Color,
    colorTexto: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(colorTarjeta, RoundedCornerShape(8.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(valor, color = colorValor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(etiqueta, color = colorTexto, fontSize = 12.sp)
    }
}

@Composable
fun PantallaRutinaActiva(
    diaTitulo: String,
    colorTarjeta: Color,
    colorTexto: Color,
    onFinalizar: () -> Unit
) {
    var hecho1 by remember(diaTitulo) { mutableStateOf(false) }
    var hecho2 by remember(diaTitulo) { mutableStateOf(false) }
    var hecho3 by remember(diaTitulo) { mutableStateOf(false) }
    var hecho4 by remember(diaTitulo) { mutableStateOf(false) }
    val esRutinaBrazo = diaTitulo.contains("brazo", ignoreCase = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("Rutina Activa ⚡", color = EvoCyan, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(diaTitulo, color = EvoGrayLight, fontSize = 15.sp)
        Spacer(Modifier.height(20.dp))

        if (esRutinaBrazo) {
            TarjetaEjercicioRutina(
                titulo = "1. Curl de bíceps",
                detalle = "Series: 3 | Repeticiones: 12 | Descanso: 60 s",
                completado = hecho1,
                colorTarjeta = colorTarjeta,
                colorTexto = colorTexto,
                onToggle = { hecho1 = !hecho1 }
            )

            Spacer(Modifier.height(12.dp))

            TarjetaEjercicioRutina(
                titulo = "2. Curl martillo",
                detalle = "Series: 3 | Repeticiones: 12 | Descanso: 60 s",
                completado = hecho2,
                colorTarjeta = colorTarjeta,
                colorTexto = colorTexto,
                onToggle = { hecho2 = !hecho2 }
            )

            Spacer(Modifier.height(12.dp))

            TarjetaEjercicioRutina(
                titulo = "3. Extensiones de tríceps",
                detalle = "Series: 3 | Repeticiones: 12 | Descanso: 60 s",
                completado = hecho3,
                colorTarjeta = colorTarjeta,
                colorTexto = colorTexto,
                onToggle = { hecho3 = !hecho3 }
            )

            Spacer(Modifier.height(12.dp))

            TarjetaEjercicioRutina(
                titulo = "4. Fondos de tríceps",
                detalle = "Series: 3 | Repeticiones: 10 | Descanso: 60 s",
                completado = hecho4,
                colorTarjeta = colorTarjeta,
                colorTexto = colorTexto,
                onToggle = { hecho4 = !hecho4 }
            )
        } else {
            TarjetaEjercicioRutina(
                titulo = "1.Press de Banca Plano",
                detalle = "Series: 4 | Repeticiones: 10-12 | Descanso: 90 s",
                completado = hecho1,
                colorTarjeta = colorTarjeta,
                colorTexto = colorTexto,
                onToggle = { hecho1 = !hecho1 }
            )

            Spacer(Modifier.height(16.dp))

            TarjetaEjercicioRutina(
                titulo = "2.Dominadas / Jalon al Pecho",
                detalle = "Series: 4 | Repeticiones: 8-10 | Descanso: 90 s",
                completado = hecho2,
                colorTarjeta = colorTarjeta,
                colorTexto = colorTexto,
                onToggle = { hecho2 = !hecho2 }
            )
        }

        Spacer(Modifier.height(28.dp))

        Button(
            onClick = onFinalizar,
            colors = ButtonDefaults.buttonColors(containerColor = EvoCyan),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Finalizar Entrenamiento", color = EvoBgDark, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TarjetaEjercicioRutina(
    titulo: String,
    detalle: String,
    completado: Boolean,
    colorTarjeta: Color,
    colorTexto: Color,
    onToggle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorTarjeta, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text(titulo, color = colorTexto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(detalle, color = EvoGrayLight, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onToggle,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (completado) EvoPurple else EvoGreen
            ),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (completado) "Completado ✓" else "Marcar como Hecho",
                color = if (completado) EvoWhite else EvoBgDark,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PantallaBiblioteca(colorTarjeta: Color, colorTexto: Color, onRegresar: () -> Unit) {
    val context = LocalContext.current
    val ejercicios = listOf(
        EjercicioCatalogo("🏋️ Sentadilla Libre con Barra", "Grupo Muscular: Piernas / Cuadriceps", "Dia 2", "4 series de 10 repeticiones con espalda recta y profundidad controlada."),
        EjercicioCatalogo("💪 Press Militar de Hombros", "Grupo Muscular: Hombros / Deltoides", "Dia 1", "4 series de 12 repeticiones sin balancear el torso."),
        EjercicioCatalogo("🔥 Peso Muerto Rumano", "Grupo Muscular: Isquiotibiales / Espalda Baja", "Dia 2", "3 series de 10 repeticiones manteniendo barra pegada a las piernas.")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("Biblioteca de Ejercicios 📚", color = EvoCyan, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Selecciona un ejercicio para ver detalles", color = EvoGrayLight, fontSize = 14.sp)
        Spacer(Modifier.height(18.dp))

        ejercicios.forEach { item ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colorTarjeta, RoundedCornerShape(8.dp))
                    .clickable {
                        Toast.makeText(
                            context,
                            "${item.diaAsignado}: ${item.instruccion}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .padding(16.dp)
            ) {
                Text(item.nombre, color = colorTexto, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(item.grupoMuscular, color = EvoGreen, fontSize = 13.sp)
            }
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onRegresar,
            colors = ButtonDefaults.buttonColors(containerColor = EvoCyan),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Regresar al Dashboard", color = EvoBgDark, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PantallaPerfil(
    usuario: String,
    rutinasRealizadas: Int,
    diasCompletados: Int,
    semanasCompletadas: Int,
    fotoUsuario: ImageBitmap?,
    onCambiarFoto: (ImageBitmap) -> Unit,
    colorTarjeta: Color,
    colorTexto: Color,
    onRegresar: () -> Unit
) {
    val context = LocalContext.current
    val launcherGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val stream = context.contentResolver.openInputStream(uri)
            val bitmap = stream?.use { BitmapFactory.decodeStream(it) }
            if (bitmap != null) {
                onCambiarFoto(bitmap.asImageBitmap())
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Mi Perfil", color = EvoCyan, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(EvoWhite)
                .clickable { launcherGaleria.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            if (fotoUsuario != null) {
                Image(
                    bitmap = fotoUsuario,
                    contentDescription = "Foto de perfil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text("👤", color = EvoBgDark, fontSize = 54.sp)
            }
        }

        Spacer(Modifier.height(24.dp))
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Correo / Usuario:", color = EvoGrayLight, fontSize = 14.sp)
            Text(usuario, color = colorTexto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp))
            Text("Estado de la cuenta:", color = EvoGrayLight, fontSize = 14.sp)
            Text("Activo / Entrenando", color = EvoGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colorTarjeta, RoundedCornerShape(8.dp))
                    .padding(14.dp)
            ) {
                Text("Progreso registrado", color = EvoCyan, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("• Rutinas realizadas: $rutinasRealizadas", color = colorTexto, fontSize = 14.sp)
                Text("• Días completados: $diasCompletados", color = colorTexto, fontSize = 14.sp)
                Text("• Semanas completadas: $semanasCompletadas", color = colorTexto, fontSize = 14.sp)
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onRegresar,
            colors = ButtonDefaults.buttonColors(containerColor = EvoCyan),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Volver al Dashboard", color = EvoBgDark, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PantallaAjustes(colorTarjeta: Color, colorTexto: Color, onRegresar: () -> Unit) {
    val context = LocalContext.current
    var notif by remember { mutableStateOf(true) }
    var hidratacion by remember { mutableStateOf(true) }
    var sonido by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("Ajustes de la App ⚙️", color = EvoCyan, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Configura tus preferencias EvoFit", color = EvoGrayLight, fontSize = 14.sp)
        Spacer(Modifier.height(20.dp))

        ItemAjuste("Notificaciones de Entrenamiento", "Recordatorio para no perder tu rutina", notif, colorTarjeta, colorTexto) { notif = it }
        Spacer(Modifier.height(12.dp))
        ItemAjuste("Alerta de Hidratacion", "Recordatorio de agua entre series", hidratacion, colorTarjeta, colorTexto) { hidratacion = it }
        Spacer(Modifier.height(12.dp))
        ItemAjuste("Efectos de Sonido", "Sonido al terminar descansos o series", sonido, colorTarjeta, colorTexto) { sonido = it }

        Spacer(Modifier.height(18.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colorTarjeta, RoundedCornerShape(8.dp))
                .padding(14.dp)
        ) {
            Text("Próximas versiones (alcance futuro)", color = EvoCyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "• Personalización avanzada de rutinas\n• Más idiomas y temas de fondo\n• Integración de música durante el entrenamiento",
                color = EvoGrayLight,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { Toast.makeText(context, "Caché limpiada correctamente", Toast.LENGTH_SHORT).show() },
            colors = ButtonDefaults.buttonColors(containerColor = EvoGreen),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Limpiar Cache de la App", color = EvoBgDark, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onRegresar,
            colors = ButtonDefaults.buttonColors(containerColor = colorTarjeta),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Volver al Dashboard", color = colorTexto, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ItemAjuste(
    titulo: String,
    subtitulo: String,
    activo: Boolean,
    colorTarjeta: Color,
    colorTexto: Color,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorTarjeta, RoundedCornerShape(8.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(titulo, color = colorTexto, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(subtitulo, color = EvoGrayLight, fontSize = 12.sp)
        }
        Switch(
            checked = activo,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = EvoPurple,
                checkedTrackColor = EvoPurple.copy(alpha = 0.4f)
            )
        )
    }
}

@Composable
fun PantallaPersonalizacion(
    temaActual: String,
    colorTarjeta: Color,
    colorTexto: Color,
    onCambiarTema: (String) -> Unit,
    onRegresar: () -> Unit
) {
    val opciones = listOf("Modo Oscuro Cyber", "Modo Claro Profesional", "Modo Degradado Cosmico")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text("Personalizacion del Tema", color = EvoCyan, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Selecciona la paleta de color para EvoFit:", color = EvoGrayLight, fontSize = 14.sp)
        Spacer(Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colorTarjeta, RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            opciones.forEach { opcion ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCambiarTema(opcion) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = (temaActual == opcion),
                        onClick = { onCambiarTema(opcion) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = EvoPurple,
                            unselectedColor = EvoGrayLight
                        )
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(opcion, color = colorTexto, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(Modifier.weight(1f))
        Button(
            onClick = onRegresar,
            colors = ButtonDefaults.buttonColors(containerColor = EvoCyan),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Aplicar y Volver", color = EvoBgDark, fontWeight = FontWeight.Bold)
        }
    }
}