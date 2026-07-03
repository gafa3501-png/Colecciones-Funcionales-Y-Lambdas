/**
 * Ejercicio 5: It y Scope Functions (run, apply, also, let)
 *
 * Implementa los métodos de esta clase para que pasen todos los tests
 * del archivo Ejercicio5ItScopeFunctionsTest.kt
 *
 * IMPORTANTE: No modifiques la firma de los métodos, solo implementa su lógica.
 * IMPORTANTE: Debes usar las scope functions indicadas en cada sección.
 */

data class Usuario(
    var id: Int = 0,
    var nombre: String = "",
    var email: String = "",
    var activo: Boolean = false,
    var roles: MutableList<String> = mutableListOf(),
    var configuracion: ConfiguracionUsuario = ConfiguracionUsuario(),
)

data class ConfiguracionUsuario(
    var tema: String = "claro",
    var idioma: String = "es",
    var notificaciones: Boolean = true,
    var nivelPrivacidad: Int = 1,
)

data class Validacion(
    val campo: String,
    val valido: Boolean,
    val mensaje: String,
)

class UsuarioBuilder {
    // Parte A: Uso del parámetro implícito 'it'

    fun procesarNumeros(numeros: List<Int>): List<Int> {
        return numeros.filter { it % 2 == 0 }
            .map { it * 10 }
    }

    fun validarUsuarios(usuarios: List<Usuario>): List<List<Validacion>> {
        return usuarios.map {
            listOf(
                Validacion(
                    campo = "nombre",
                    valido = it.nombre.isNotEmpty(),
                    mensaje = "El nombre no puede estar vacío"
                ),
                Validacion(campo = "email", valido = '@' in it.email, mensaje = "El email debe contener un @"),
                Validacion(
                    campo = "roles",
                    valido = it.roles.isNotEmpty(),
                    mensaje = "El usuario debe tener al menos un rol"
                )
            )
        }
    }

    fun procesarTextos(textos: List<String>): List<String> {
        return textos.map { it.trim().lowercase() } // Modifica cada texto con 'it'
            .filter { it.isNotEmpty() }   // Filtra los que no estén vacíos
    }

    // Parte B: Función run

    fun calcularNivelAcceso(usuario: Usuario): Int {
        return usuario.run {
            val puntosActivo = if (activo) 10 else 0
            val puntosRoles = roles.size * 5
            val puntosEmail = if (email.contains("@empresa.com")) 5 else 0

            puntosActivo + puntosRoles + puntosEmail
        }
    }

    fun crearUsuarioConTipo(tipo: String): Usuario {
        return Usuario().run {
            when (tipo) {
                "ADMIN" -> {
                    roles = mutableListOf("ADMIN")
                    configuracion = ConfiguracionUsuario(nivelPrivacidad = 3, notificaciones = true)
                }

                "USER" -> {
                    roles = mutableListOf("USER")
                    configuracion = ConfiguracionUsuario(nivelPrivacidad = 1, notificaciones = false)
                }
            }
            this
        }
    }
    // Parte C: Función apply

    fun crearUsuarioCompleto(
        nombre: String,
        email: String,
        roles: List<String>,
    ): Usuario {
        return Usuario().apply {
            this.nombre = nombre
            this.email = email
            this.roles = roles.toMutableList()
            this.activo = true
            this.configuracion = ConfiguracionUsuario()
        }
    }

    fun actualizarUsuario(
        usuario: Usuario,
        actualizacion: Usuario.() -> Unit,
    ): Usuario {
        return usuario.apply(actualizacion)
    }

    // Parte D: Función also

    fun crearUsuarioConLog(
        nombre: String,
        email: String,
        onLog: (String) -> Unit,
    ): Usuario {
        return Usuario(nombre = nombre).also { onLog("Usuario creado: $nombre") }
            .also { it.email = email; onLog("Email asignado: $email") }
            .also {
                it.activo = true; onLog("Usuario activado")
            }
    }

    fun crearYValidar(
        nombre: String,
        email: String,
    ): Pair<Usuario, Boolean> {
        var esValido = false
        val usuario = Usuario(nombre = nombre, email = email).also {
            esValido = it.nombre.isNotEmpty() && '@' in it.email
        }
        return Pair(usuario, esValido)
    }


    // Parte E: Función let

    fun procesarEmailOpcional(email: String?): String {
        return email?.let { "Usuario con email: $it" } ?: "Usuario sin email"
        TODO(
            """
            Implementar usando 'let':
            - Si email no es null: "Usuario con email: [email]"
            - Si email es null: "Usuario sin email"
        """,
        )
    }

    fun generarMensajesBienvenida(usuarios: List<Usuario>): List<String> {
        return usuarios.mapNotNull { usuario ->
            usuario.takeIf { it.activo && it.email.isNotEmpty() }?.let {
                "Bienvenido/a ${it.nombre} (${it.email})"
            }
        }
        TODO(
            """
            Implementar usando 'let':
            - Solo procesar usuarios activos con email no vacío
            - Generar mensaje "Bienvenido/a [nombre] ([email])"
        """,
        )
    }

    // Parte F: Combinación de Scope Functions

    fun procesarUsuarioComplejo(datosBase: Map<String, String>): Usuario? {
        val nombre = datosBase["nombre"] ?: return null
        val email = datosBase["email"] ?: return null
        val departamento = datosBase["departamento"]

        return Usuario().run {
            apply {
                this.nombre = nombre
                this.email = email
            }.also {
                if (departamento == "IT") {
                    it.roles.add("IT_USER")
                    it.configuracion.tema = "oscuro"
                }
            }
        }
        TODO(
            """
            Implementar combinando scope functions:
            1. Verificar que existan 'nombre' y 'email' (si no, retornar null)
            2. Crear usuario con 'run'
            3. Configurar propiedades con 'apply'
            4. Si departamento es "IT", usar 'also' para configuración especial (tema oscuro, rol IT_USER)
            5. Retornar usuario configurado
        """,
        )
    }

    fun procesarLoteUsuarios(usuarios: List<Usuario>): List<Usuario> {
        return usuarios.map { usuario ->
            usuario.apply {
                activo = true
            }.also {
                if (it.roles.isEmpty()) it.roles.add("USER")
            }.apply {
                configuracion.notificaciones = true
            }.run {
                if (nombre == "Admin") {
                    roles.add("ADMIN")
                    configuracion.nivelPrivacidad = 3
                }
                this
            }
        }
        TODO(
            """
            Implementar pipeline con scope functions:
            1. Activar todos los usuarios (apply)
            2. Asignar rol USER si no tienen roles (also)
            3. Configurar notificaciones = true (apply)
            4. Si nombre es "Admin", agregar rol ADMIN y nivelPrivacidad = 3 (run)
        """,
        )
    }

    fun parsearYCrearUsuario(datosRaw: String): Usuario? {
        return try {
            val mapa = datosRaw.split("|")
                .filter { it.contains(":") }
                .associate {
                    val partes = it.split(":")
                    partes[0].trim() to partes[1].trim()
                }

            if (mapa.isEmpty()) return null

            Usuario().apply {
                id = mapa["id"]?.toIntOrNull() ?: 0
                nombre = mapa["nombre"] ?: ""
                email = mapa["email"] ?: ""
                activo = mapa["activo"]?.toBooleanStrictOrNull() ?: false
                mapa["roles"]?.let { r ->
                    roles = r.split(",").map { it.trim() }.toMutableList()
                }
                configuracion = ConfiguracionUsuario().apply {
                    tema = mapa["tema"] ?: "claro"
                    idioma = mapa["idioma"] ?: "es"
                }
            }
        } catch (e: Exception) {
            null
        }


        TODO(
            """
            Implementar parsing completo:
            1. Parsear formato "clave:valor|clave:valor|..."
            2. Crear usuario con los datos parseados
            3. Usar scope functions apropiadas para cada transformación
            4. Retornar null si el formato es inválido
        """,
        )
    }
}


