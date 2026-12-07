package app.jeetarc.simpledownloader;

/*
* Copyright (c) 2026 Jeet / Jeetarc.
*
* This source code is part of SimpleDownloader.
*/

import android.Manifest
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentStatePagerAdapter
import androidx.viewpager.widget.ViewPager

import com.jeetarc.simpledownloader.DownloadTask
import com.jeetarc.simpledownloader.SimpleDownloader

import app.jeetarc.simpledownloader.databinding.MainBinding


class MainActivity: AppCompatActivity() {
	private lateinit var binding: MainBinding
	private lateinit var navBarAdapter: NavBarAdapter
	private lateinit var selectedItemPref: SharedPreferences
	private lateinit var app: App
	
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		binding = MainBinding.inflate(layoutInflater)
		setContentView(binding.root)
		app = application as App
		selectedItemPref = getSharedPreferences("selected item", MODE_PRIVATE)
		
		binding.bottomNav.menu.clear()
		binding.bottomNav.menu.add(0, 0, 0, "Input").setIcon(R.drawable.icon_add_link_outline)
		binding.bottomNav.menu.add(0, 1, 1, "Tasks").setIcon(R.drawable.icon_dynamic_feed_outline)
		binding.bottomNav.itemActiveIndicatorColor = ColorStateList.valueOf(Color.TRANSPARENT)
		
		binding.bottomNav.setOnItemSelectedListener { item ->
			binding.viewPagerNav.setCurrentItem(item.itemId, true)
			true
		}
		
		setupViewPager()
		setupDownloaderListener()
		requestNotificationPermission()
		handleNotificationClick(intent)
	}
	
	override fun onNewIntent(intent: Intent) {
		super.onNewIntent(intent)
		setIntent(intent)
		handleNotificationClick(intent)
	}
	
	private fun setupViewPager() {
		navBarAdapter = NavBarAdapter(supportFragmentManager)
		binding.viewPagerNav.adapter = navBarAdapter
		
		binding.viewPagerNav.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
			override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}
			override fun onPageScrollStateChanged(state: Int) {}
			
			override fun onPageSelected(position: Int) {
				binding.bottomNav.menu.findItem(position).isChecked = true
				selectedItemPref.edit().putInt("selectedItem", position).apply()
			}
		})
		
		val selectedItem = selectedItemPref.getInt("selectedItem", 0)
		binding.viewPagerNav.currentItem = selectedItem
		binding.bottomNav.menu.findItem(selectedItem)?.isChecked = true
	}
	
	private fun setupDownloaderListener() {
		app.getDownloader().addListener(object : SimpleDownloader.Listener {
			override fun onComplete(outputUri: Uri?, task: DownloadTask) {
				App.showToast("Download complete!")
			}
			
			override fun onError(outputUri: Uri?, err: Exception, task: DownloadTask) {
				App.showToast("Download failed: " + err.message)
			}
		})
	}
	
	private class NavBarAdapter(fragmentManager: FragmentManager) : FragmentStatePagerAdapter(fragmentManager) {
		override fun getCount(): Int = 2
		
		override fun getItem(position: Int): Fragment {
			return when (position) {
				0 -> DownloadFragment()
				1 -> TaskListFragment()
				else -> throw IllegalStateException("Invalid page position: $position")
			}
		}
	}
	
	private fun requestNotificationPermission() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
			ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
		}
	}
	
	private fun handleNotificationClick(intent: Intent?) {
		val pageIndex = intent?.getIntExtra("page_index", -1) ?: -1
		
		if (pageIndex != -1) {
			binding.viewPagerNav.currentItem = pageIndex
			binding.bottomNav.menu.getItem(pageIndex).isChecked = true
		}
	}
	
	override fun onDestroy() {
		app.getDownloader().releaseAllCallbacks()
		super.onDestroy()
	}
}
