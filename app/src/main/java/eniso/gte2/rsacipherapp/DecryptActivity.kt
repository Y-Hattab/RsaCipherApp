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
import javax.crypto.Cipher

class DecryptActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_decrypt)

        // Toolbar + back
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarDecrypt)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val rootView = findViewById<View>(R.id.rootDecrypt)

        val etCiphertextToDecrypt = findViewById<EditText>(R.id.etCiphertextToDecrypt)
        val etDecryptedMessage = findViewById<EditText>(R.id.etDecryptedMessage)

        val btnDecrypt = findViewById<MaterialButton>(R.id.btnDecrypt)
        val btnCopyDecrypted = findViewById<MaterialButton>(R.id.btnCopyDecrypted)
        val btnShareDecrypted = findViewById<MaterialButton>(R.id.btnShareDecrypted)

        // New buttons from updated XML
        val btnPasteCiphertext = findViewById<MaterialButton>(R.id.btnPasteCiphertext)
        val btnClearCiphertextInput = findViewById<MaterialButton>(R.id.btnClearCiphertextInput)
        val btnClearDecrypted = findViewById<MaterialButton>(R.id.btnClearDecrypted)

        val progress = findViewById<LinearProgressIndicator>(R.id.progressDecrypt)

        fun snack(msg: String) {
            Snackbar.make(rootView, msg, Snackbar.LENGTH_SHORT).show()
        }

        fun updateResultButtons() {
            val hasResult = etDecryptedMessage.text?.toString()?.isNotBlank() == true
            btnCopyDecrypted.isEnabled = hasResult
            btnShareDecrypted.isEnabled = hasResult
            btnClearDecrypted.isEnabled = hasResult
        }

        updateResultButtons()

        btnPasteCiphertext.setOnClickListener {
            val clip = getClipboardText()
            if (clip.isBlank()) snack("Clipboard vide")
            else etCiphertextToDecrypt.setText(clip.trim())
        }

        btnClearCiphertextInput.setOnClickListener {
            etCiphertextToDecrypt.setText("")
            snack("Texte chiffré effacé")
        }

        btnClearDecrypted.setOnClickListener {
            etDecryptedMessage.setText("")
            updateResultButtons()
            snack("Résultat effacé")
        }

        btnDecrypt.setOnClickListener {
            val kp = KeyStoreRam.keyPair
            if (kp == null) {
                snack("Aucune clé privée en mémoire. Générez des clés d'abord.")
                return@setOnClickListener
            }

            val cipher64 = etCiphertextToDecrypt.text.toString().trim()
            if (cipher64.isBlank()) {
                snack("Texte chiffré manquant")
                return@setOnClickListener
            }

            // UX: loading + anti double click
            btnDecrypt.isEnabled = false
            progress.visibility = View.VISIBLE

            try {
                val encryptedBytes = Base64.decode(cipher64, Base64.NO_WRAP)

                val cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding")
                cipher.init(Cipher.DECRYPT_MODE, kp.private)

                val decryptedBytes = cipher.doFinal(encryptedBytes)
                val message = String(decryptedBytes, Charsets.UTF_8)

                etDecryptedMessage.setText(message)
                snack("Message déchiffré")
            } catch (e: Exception) {
                snack("Impossible de déchiffrer : mauvais message ou mauvaise clé")
            } finally {
                progress.visibility = View.GONE
                btnDecrypt.isEnabled = true
                updateResultButtons()
            }
        }

        btnCopyDecrypted.setOnClickListener {
            val text = etDecryptedMessage.text.toString()
            if (text.isBlank()) {
                snack("Aucun message à copier")
                return@setOnClickListener
            }
            copyToClipboard(text)
            snack("Message copié")
        }

        btnShareDecrypted.setOnClickListener {
            val text = etDecryptedMessage.text.toString()
            if (text.isBlank()) {
                snack("Aucun message à partager")
                return@setOnClickListener
            }
            shareText(text, "Partager le message")
        }
    }

    private fun getClipboardText(): String {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = clipboard.primaryClip ?: return ""
        if (clip.itemCount <= 0) return ""
        return clip.getItemAt(0).coerceToText(this)?.toString() ?: ""
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("decrypted_message", text))
    }

    private fun shareText(text: String, chooserTitle: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, chooserTitle))
    }
}
