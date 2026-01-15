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
import java.security.KeyFactory
import java.security.spec.X509EncodedKeySpec
import javax.crypto.Cipher

class EncryptActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_encrypt)

        // Toolbar + back
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarEncrypt)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val rootView = findViewById<View>(R.id.rootEncrypt)

        val etRecipientPublicKey = findViewById<EditText>(R.id.etRecipientPublicKey)
        val etPlainMessage = findViewById<EditText>(R.id.etPlainMessage)
        val etCiphertext = findViewById<EditText>(R.id.etCiphertext)

        val btnEncrypt = findViewById<MaterialButton>(R.id.btnEncrypt)
        val btnCopyCiphertext = findViewById<MaterialButton>(R.id.btnCopyCiphertext)
        val btnShareCiphertext = findViewById<MaterialButton>(R.id.btnShareCiphertext)

        // New buttons from updated XML
        val btnPasteRecipientKey = findViewById<MaterialButton>(R.id.btnPasteRecipientKey)
        val btnClearRecipientKey = findViewById<MaterialButton>(R.id.btnClearRecipientKey)
        val btnPastePlain = findViewById<MaterialButton>(R.id.btnPastePlain)
        val btnClearPlain = findViewById<MaterialButton>(R.id.btnClearPlain)
        val btnClearCiphertext = findViewById<MaterialButton>(R.id.btnClearCiphertext)

        val progress = findViewById<LinearProgressIndicator>(R.id.progressEncrypt)

        fun snack(msg: String) {
            Snackbar.make(rootView, msg, Snackbar.LENGTH_SHORT).show()
        }

        fun updateResultButtons() {
            val hasResult = etCiphertext.text?.toString()?.isNotBlank() == true
            btnCopyCiphertext.isEnabled = hasResult
            btnShareCiphertext.isEnabled = hasResult
            btnClearCiphertext.isEnabled = hasResult
        }

        updateResultButtons()

        btnPasteRecipientKey.setOnClickListener {
            val clip = getClipboardText()
            if (clip.isBlank()) snack("Clipboard vide")
            else etRecipientPublicKey.setText(clip.trim())
        }

        btnClearRecipientKey.setOnClickListener {
            etRecipientPublicKey.setText("")
            snack("Clé destinataire effacée")
        }

        btnPastePlain.setOnClickListener {
            val clip = getClipboardText()
            if (clip.isBlank()) snack("Clipboard vide")
            else etPlainMessage.setText(clip)
        }

        btnClearPlain.setOnClickListener {
            etPlainMessage.setText("")
            snack("Message effacé")
        }

        btnClearCiphertext.setOnClickListener {
            etCiphertext.setText("")
            updateResultButtons()
            snack("Résultat effacé")
        }

        btnEncrypt.setOnClickListener {
            val pub64 = etRecipientPublicKey.text.toString().trim()
            val message = etPlainMessage.text.toString()

            if (pub64.isBlank() || message.isBlank()) {
                snack("Clé publique ou message manquant")
                return@setOnClickListener
            }

            // UX: loading + anti double click
            btnEncrypt.isEnabled = false
            progress.visibility = View.VISIBLE

            try {
                val publicKeyBytes = Base64.decode(pub64, Base64.NO_WRAP)
                val publicKey = KeyFactory.getInstance("RSA")
                    .generatePublic(X509EncodedKeySpec(publicKeyBytes))

                val cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding")
                cipher.init(Cipher.ENCRYPT_MODE, publicKey)

                val encryptedBytes = cipher.doFinal(message.toByteArray(Charsets.UTF_8))
                val encryptedBase64 = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)

                etCiphertext.setText(encryptedBase64)
                snack("Message chiffré")
            } catch (e: Exception) {
                snack("Erreur : clé invalide ou message trop long")
            } finally {
                progress.visibility = View.GONE
                btnEncrypt.isEnabled = true
                updateResultButtons()
            }
        }

        btnCopyCiphertext.setOnClickListener {
            val text = etCiphertext.text.toString()
            if (text.isBlank()) {
                snack("Aucun texte chiffré à copier")
                return@setOnClickListener
            }
            copyToClipboard(text)
            snack("Texte chiffré copié")
        }

        btnShareCiphertext.setOnClickListener {
            val text = etCiphertext.text.toString()
            if (text.isBlank()) {
                snack("Aucun texte chiffré à partager")
                return@setOnClickListener
            }
            shareText(text, "Partager le texte chiffré")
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
        clipboard.setPrimaryClip(ClipData.newPlainText("ciphertext", text))
    }

    private fun shareText(text: String, chooserTitle: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, chooserTitle))
    }
}
