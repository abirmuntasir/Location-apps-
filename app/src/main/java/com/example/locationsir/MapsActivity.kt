package com.example.locationsir

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.locationsir.Model.AppUsers
import com.example.locationsir.databinding.ActivityMapsBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.auth.FirebaseAuth

class MapsActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMapsBinding
    private lateinit var mMap: GoogleMap
    private var usersList: ArrayList<AppUsers>? = null
    private var singleUser: AppUsers? = null
    private val currentUid = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Read data passed from FriendListActivity
        singleUser = intent.getSerializableExtra("SINGLE_USER") as? AppUsers
        usersList = intent.getSerializableExtra("USERS_LIST") as? ArrayList<AppUsers>

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        // Enable Marker Title InfoWindow on tap
        mMap.setOnMarkerClickListener { marker ->
            marker.showInfoWindow()
            false
        }

        if (singleUser != null) {
            plotSingleUser(singleUser!!)
        } else if (!usersList.isNullOrEmpty()) {
            plotAllUsers(usersList!!)
        } else {
            Toast.makeText(this, "No location data available", Toast.LENGTH_SHORT).show()
        }
    }

    private fun plotSingleUser(user: AppUsers) {
        val lat = user.latitude
        val long = user.longitude

        if (lat != null && long != null) {
            val position = LatLng(lat, long)
            val isMe = user.userId == currentUid
            val markerColor =
                if (isMe) BitmapDescriptorFactory.HUE_BLUE else BitmapDescriptorFactory.HUE_RED

            mMap.addMarker(
                MarkerOptions()
                    .position(position)
                    .title(user.username.ifEmpty { "User" })
                    .snippet(user.email)
                    .icon(BitmapDescriptorFactory.defaultMarker(markerColor))
            )?.showInfoWindow()

            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 15f))
        }
    }

    private fun plotAllUsers(users: List<AppUsers>) {
        val builder = LatLngBounds.Builder()
        var hasValidCoordinates = false

        for (user in users) {
            val lat = user.latitude
            val long = user.longitude

            if (lat != null && long != null) {
                val position = LatLng(lat, long)
                val isMe = user.userId == currentUid
                val markerColor =
                    if (isMe) BitmapDescriptorFactory.HUE_BLUE else BitmapDescriptorFactory.HUE_RED

                mMap.addMarker(
                    MarkerOptions()
                        .position(position)
                        .title(user.username.ifEmpty { "User" })
                        .snippet(user.email)
                        .icon(BitmapDescriptorFactory.defaultMarker(markerColor))
                )

                builder.include(position)
                hasValidCoordinates = true
            }
        }

        if (hasValidCoordinates) {
            val bounds = builder.build()
            val padding = 100 // offset from edges in pixels
            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding))
        }
    }
}