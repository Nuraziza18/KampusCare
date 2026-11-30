package com.kampuscare.app

import android.os.Bundle
import android.util.Log
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.kampuscare.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var b: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "MainActivity onCreate (savedState=${savedInstanceState != null})")
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)
        setSupportActionBar(b.toolbar)

        if (savedInstanceState == null) show(HomeFragment())

        b.bottomNav.setOnItemSelectedListener { item ->
            supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
            show(when (item.itemId) {
                R.id.nav_list -> ListFragment()
                R.id.nav_settings -> SettingsFragment()
                else -> HomeFragment()
            })
            true
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    supportFragmentManager.backStackEntryCount > 0 -> supportFragmentManager.popBackStack()
                    b.bottomNav.selectedItemId != R.id.nav_home -> b.bottomNav.selectedItemId = R.id.nav_home
                    else -> { isEnabled = false; onBackPressedDispatcher.onBackPressed() }
                }
            }
        })
    }

    private fun show(f: Fragment) {
        supportFragmentManager.beginTransaction().replace(R.id.fragmentContainer, f).commit()
    }

    fun openDetail(id: Long) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, DetailFragment.newInstance(id))
            .addToBackStack(null).commit()
    }

    override fun onStart() { super.onStart(); Log.d(TAG, "MainActivity onStart") }
    override fun onResume() { super.onResume(); Log.d(TAG, "MainActivity onResume") }
    override fun onPause() { super.onPause(); Log.d(TAG, "MainActivity onPause") }
    override fun onStop() { super.onStop(); Log.d(TAG, "MainActivity onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d(TAG, "MainActivity onDestroy (changing=$isChangingConfigurations)") }

    companion object { const val TAG = "KampusCare" }
}
