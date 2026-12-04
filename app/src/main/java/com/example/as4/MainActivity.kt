package com.example.as4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.as4.ui.theme.AS4Theme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AS4Theme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                ) {
                    // check if user is already logged in
                    val loggedIn = PrefsHelper.isLoggedIn(this)

                    // get saved session details
                    val (uid, name, role) = PrefsHelper.getSession(this)

                    // pass session info to nav graph
                    NavGraph(
                        isLoggedIn = loggedIn,
                        userId = uid,
                        userFullName = name,
                        userRole = role
                    )
                }
            }
        }
    }
}
