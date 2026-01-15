package eniso.gte2.rsacipherapp

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.snackbar.Snackbar
import java.security.KeyPairGenerator

class GenerateKeysActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_generate_keys)

        // Toolbar + back
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarGenerate)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val rootView = findViewById<View>(R.id.rootGenerate)

        val btnGenerateKeys = findViewById<MaterialButton>(R.id.btnGenerateKeys)
        val btnCopy = findViewById<MaterialButton>(R.id.btnCopyMyPublicKey)
        val btnShare = findViewById<MaterialButton>(R.id.btnShareMyPublicKey)
        val etMyPublicKey = findViewById<EditText>(R.id.etMyPublicKey)
        val progress = findViewById<LinearProgressIndicator>(R.id.progressGenerate)

        fun updateButtons() {
            val hasText = etMyPublicKey.text?.toString()?.isNotBlank() == true
            btnCopy.isEnabled = hasText
            btnShare.isEnabled = hasText
        }

        fun showSnack(message: String) {
            Snackbar.make(rootView, message, Snackbar.LENGTH_SHORT).show()
        }

        // If already generated in this session, show it
        KeyStoreRam.keyPair?.let { kp ->
            val pub64 = Base64.encodeToString(kp.public.encoded, Base64.NO_WRAP)
            etMyPublicKey.setText(pub64)
        }
        updateButtons()

        btnGenerateKeys.setOnClickListener {
            // UX: loading + disable to prevent double clicks
            btnGenerateKeys.isEnabled = false
            progress.visibility = View.VISIBLE

            try {
                val keyGen = KeyPairGenerator.getInstance("RSA")
                keyGen.initialize(2048)
                KeyStoreRam.keyPair = keyGen.generateKeyPair()

                val pub64 = Base64.encodeToString(KeyStoreRam.keyPair!!.public.encoded, Base64.NO_WRAP)
                etMyPublicKey.setText(pub64)

                showSnack("Clés générées (session)")
            } catch (e: Exception) {
                showSnack("Erreur lors de la génération des clés")
            } finally {
                progress.visibility = View.GONE
                btnGenerateKeys.isEnabled = true
                updateButtons()
            }
        }

        btnCopy.setOnClickListener {
            val text = etMyPublicKey.text.toString()
            if (text.isBlank()) {
                showSnack("Aucune clé à copier")
                return@setOnClickListener
            }
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("public_key", text))
            showSnack("Clé publique copiée")
        }

        btnShare.setOnClickListener {
            val text = etMyPublicKey.text.toString()
            if (text.isBlank()) {
                showSnack("Aucune clé à partager")
                return@setOnClickListener
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            startActivity(Intent.createChooser(intent, "Partager la clé publique"))
        }
    }
}
