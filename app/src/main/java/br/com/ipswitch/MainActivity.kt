package br.com.ipswitch

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.wireguard.android.backend.Backend
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import java.io.InputStream
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private lateinit var backend: Backend
    private lateinit var status: TextView
    private var config: Config? = null
    private val tunnel = AppTunnel()
    private val ioExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private val importCode = 41
    private val vpnCode = 42

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        backend = GoBackend(this)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 64, 36, 36)
            setBackgroundColor(0xFFF5F5F5.toInt())
        }
        val title = TextView(this).apply {
            text = "IP SWITCH"
            textSize = 28f
            setTextColor(0xFF202020.toInt())
        }
        status = TextView(this).apply {
            text = "Desconectado\nImporte uma configuração WireGuard para começar."
            textSize = 16f
            setTextColor(0xFF555555.toInt())
            setPadding(0, 28, 0, 28)
        }
        val importButton = Button(this).apply {
            text = "IMPORTAR CONFIGURAÇÃO (.conf)"
            setOnClickListener {
                val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                }
                startActivityForResult(pick, importCode)
            }
        }
        val connectButton = Button(this).apply {
            text = "CONECTAR"
            setOnClickListener { connect() }
        }
        val disconnectButton = Button(this).apply {
            text = "DESCONECTAR"
            setOnClickListener { disconnect() }
        }
        val note = TextView(this).apply {
            text = "O IP só muda quando existe um servidor VPN válido na configuração. O app não fornece servidores."
            textSize = 13f
            setTextColor(0xFF777777.toInt())
            setPadding(0, 28, 0, 0)
        }
        page.addView(title)
        page.addView(status)
        page.addView(importButton)
        page.addView(connectButton)
        page.addView(disconnectButton)
        page.addView(note)
        setContentView(page)
    }

    @Deprecated("Deprecated in Android API; retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == importCode && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try {
                contentResolver.openInputStream(uri).use { stream: InputStream? ->
                    if (stream == null) error("Não foi possível abrir o arquivo.")
                    config = Config.parse(stream)
                }
                status.text = "Configuração importada. Pronto para conectar."
                Toast.makeText(this, "Configuração carregada", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                config = null
                status.text = "Falha ao ler a configuração."
                Toast.makeText(this, e.message ?: "Arquivo inválido", Toast.LENGTH_LONG).show()
            }
        } else if (requestCode == vpnCode) {
            if (resultCode == RESULT_OK) startTunnel()
            else status.text = "Permissão VPN não concedida."
        }
    }

    private fun connect() {
        if (config == null) {
            Toast.makeText(this, "Importe um arquivo .conf primeiro.", Toast.LENGTH_LONG).show()
            return
        }
        val permission = VpnService.prepare(this)
        if (permission != null) startActivityForResult(permission, vpnCode) else startTunnel()
    }

    private fun startTunnel() {
        val current = config ?: return
        status.text = "Conectando..."
        ioExecutor.execute {
            try {
                backend.setState(tunnel, Tunnel.State.UP, current)
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "Não foi possível conectar."
                    Toast.makeText(this, e.message ?: "Erro no túnel", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun disconnect() {
        status.text = "Desconectando..."
        ioExecutor.execute {
            try {
                backend.setState(tunnel, Tunnel.State.DOWN, null)
                runOnUiThread { status.text = "Desconectado." }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "Falha ao desconectar."
                    Toast.makeText(this, e.message ?: "Erro ao desconectar", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroy() {
        ioExecutor.shutdown()
        super.onDestroy()
    }

    private inner class AppTunnel : Tunnel {
        override fun getName(): String = "IPSwitch"
        override fun onStateChange(newState: Tunnel.State) {
            runOnUiThread {
                status.text = if (newState == Tunnel.State.UP) "Conectado." else "Desconectado."
            }
        }
    }
}
