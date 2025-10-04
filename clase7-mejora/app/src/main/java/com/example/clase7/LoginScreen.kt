package com.example.clase7

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun LoginScreen(navController: NavController) {

    val auth = Firebase.auth
    val context = LocalContext.current
    val activity = LocalView.current.context as Activity

    var stateEmail by remember { mutableStateOf("") }
    var statePassword by remember { mutableStateOf("") }
    var stateMessage by remember { mutableStateOf("") }
    var emailMessage by remember { mutableStateOf("") }
    var passwordMessage by remember { mutableStateOf("") }


    val routeUsers = stringResource(R.string.route_users)
    val routeRegister = stringResource(R.string.route_register)

    val cdUserIcon = stringResource(R.string.cd_user_icon)
    val cdEmailIcon = stringResource(R.string.cd_email_icon)
    val cdPasswordIcon = stringResource(R.string.cd_password_icon)


    val titleLogin = stringResource(R.string.login_screen_text)
    val labelEmail = stringResource(R.string.fields_email)
    val labelPassword = stringResource(R.string.fields_password)
    val btnLoginText = stringResource(R.string.login_screen_login_button)
    val btnGoRegisterText = stringResource(R.string.login_screen_register_button)


    val loginFailText = context.getString(R.string.login_screen_fail)

    Column(
        modifier = Modifier
            .padding(4.dp)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Image(
            imageVector = Icons.Filled.Person,
            contentDescription = cdUserIcon,
            modifier = Modifier.size(150.dp)
        )

        Text(
            text = titleLogin,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0066B3)
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = stateEmail,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Email,
                    contentDescription = cdEmailIcon
                )
            },
            onValueChange = { stateEmail = it },
            label = { Text(labelEmail) },
            supportingText = {
                if (emailMessage.isNotEmpty()) {
                    Text(text = emailMessage, color = Color.Red)
                }
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = statePassword,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = cdPasswordIcon
                )
            },
            onValueChange = { statePassword = it },
            label = { Text(labelPassword) },
            supportingText = {
                if (passwordMessage.isNotEmpty()) {
                    Text(text = passwordMessage, color = Color.Red)
                }
            },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrect = false
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                val emailValidation = validateEmail(stateEmail)
                val passwordValidation = validatePassword(statePassword)

                emailMessage = emailValidation.second
                passwordMessage = passwordValidation.second

                if (emailValidation.first && passwordValidation.first) {
                    auth.signInWithEmailAndPassword(stateEmail, statePassword)
                        .addOnCompleteListener(activity) { task ->
                            stateMessage = if (task.isSuccessful) {
                                navController.navigate(routeUsers)
                                ""
                            } else {

                                loginFailText
                            }
                        }
                } else {
                    val combinedValidation =
                        (if (emailValidation.second.isNotBlank()) emailValidation.second else "") + " " +
                                (if (passwordValidation.second.isNotBlank()) passwordValidation.second else "")
                    Toast.makeText(activity, combinedValidation.trim(), Toast.LENGTH_SHORT).show()
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFC9252B),
                contentColor = Color.White
            )
        ) {
            Text(btnLoginText)
        }

        Text(text = stateMessage)

        Button(
            onClick = {

                navController.navigate(routeRegister)
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFEAB1A7),
                contentColor = Color.White
            )
        ) {
            Text(btnGoRegisterText)
        }
    }
}
