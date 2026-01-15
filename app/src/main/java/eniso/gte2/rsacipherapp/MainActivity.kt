package eniso.gte2.rsacipherapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.snackbar.Snackbar
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen


class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarMain)
        setSupportActionBar(toolbar)

        val rootView = findViewById<android.view.View>(R.id.rootMain)

        val btnAbout = findViewById<Button>(R.id.btnGoAbout)
        val btnGenerate = findViewById<Button>(R.id.btnGoGenerate)
        val btnEncrypt = findViewById<Button>(R.id.btnGoEncrypt)
        val btnDecrypt = findViewById<Button>(R.id.btnGoDecrypt)

        btnAbout.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }

        btnGenerate.setOnClickListener {
            startActivity(Intent(this, GenerateKeysActivity::class.java))
        }

        btnEncrypt.setOnClickListener {
            startActivity(Intent(this, EncryptActivity::class.java))
        }


        btnDecrypt.setOnClickListener {
            if (KeyStoreRam.keyPair == null) {
                Snackbar.make(
                    rootView,
                    "Veuillez d'abord générer une paire de clés RSA",
                    Snackbar.LENGTH_SHORT
                ).show()
            } else {
                startActivity(Intent(this, DecryptActivity::class.java))
            }
        }
    }
}
