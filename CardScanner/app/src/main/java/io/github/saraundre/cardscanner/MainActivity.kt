package io.github.saraundre.cardscanner

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import io.github.saraundre.cardscanner.constants.Constants.Companion.REQUIRED_PERMISSIONS

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        requestAllPermissions()
    }
//**********************************************************************************************************//
    private val multiPermissionCallback =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { map ->
            // The camera is the only permission the app needs
            if (map.values.any { granted -> !granted }) {
                Toast.makeText(this, "Camera permission is needed to scan cards", Toast.LENGTH_SHORT).show()
            }
        }
//**********************************************************************************************************//
    private fun requestAllPermissions(){
        multiPermissionCallback.launch(REQUIRED_PERMISSIONS)
    }
//**********************************************************************************************************//

}