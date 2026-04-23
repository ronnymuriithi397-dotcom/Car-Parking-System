package com.example.carparkingsystem.data

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.carparkingsystem.models.CarModel
import com.example.carparkingsystem.navigation.ROUTE_DASHBOARD
import com.example.carparkingsystem.navigation.ROUTE_VIEW_CARS
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttp
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import java.io.InputStream

class CarViewModel:ViewModel() {
    val cloudinaryUrl = "https://api.cloudinary.com/v1_1/dbrekqwai/image/upload"
    val uploadPreset = "plc_folder"

    fun uploadCar(imageUri: Uri?,plate_number:String,phone_number:String,vehicle_type:String,driver_name:String,
                      context: Context,navController: NavController){

        viewModelScope.launch (Dispatchers.IO){
            try {
                val imageUrl = imageUri?.let { uploadToCloudinary(context,it) }
                val ref = FirebaseDatabase.getInstance().getReference("Cars").push()
                val carData = mapOf(
                    "id" to ref.key,
                    "plate_number" to plate_number,
                    "phone_number" to phone_number,
                    "vehicle_type" to vehicle_type,
                    "driver_name" to driver_name,
                    "imageUrl" to imageUrl
                )
                ref.setValue(carData).await()
                withContext(Dispatchers.Main){
                    Toast.makeText(context,"Car saved Successfully",Toast.LENGTH_LONG).show()
                    navController.navigate(ROUTE_VIEW_CARS)
                }

            }catch (e: Exception){
                withContext(Dispatchers.Main){
                    Toast.makeText(context,"Car not saved",Toast.LENGTH_LONG).show()
                }
            }
        }
    }


    private fun uploadToCloudinary(context:Context,uri: Uri):String{
        val contentResolver = context.contentResolver
        val inputStream: InputStream? = contentResolver.openInputStream(uri)
        val fileBytes = inputStream?.readBytes() ?: throw  Exception("Image read failed")
        val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("file","image.jpg",
                RequestBody.create("image/*".toMediaTypeOrNull(),fileBytes))
            .addFormDataPart("upload_preset",uploadPreset).build()
        val request = Request.Builder().url(cloudinaryUrl).post(requestBody).build()
        val response = OkHttpClient().newCall(request).execute()
        if(!response.isSuccessful) throw Exception("Upload failed")
        val responseBody = response.body?.string()
        val secureUrl = Regex("\"secure_url\":\"(.*?)\"")
            .find(responseBody ?: "")?.groupValues?.get(1)
        return secureUrl ?: throw Exception("Failed to get image URL")
    }
    private val _cars = mutableStateListOf<CarModel>()
    val cars: List<CarModel> = _cars
    fun fetchCar (context: Context) {
        val ref = FirebaseDatabase.getInstance().getReference("Cars")
        ref.get().addOnSuccessListener {
            snapshot ->
            _cars.clear()
            for (child in snapshot.children){
                val car = child.getValue(CarModel::class.java)
                car?.let {
                    it.id = child.key
                    _cars.add(it) }
            }
        }.addOnFailureListener{
            Toast.makeText(context,"Failed to fetch cars",Toast.LENGTH_LONG).show()
        }
    }

fun updateCar(carId: String,imageUri: Uri?, plate_number: String, phone_number: String, vehicle_type: String, driver_name: String, context: Context,navController: NavController){
    viewModelScope.launch(Dispatchers.IO) {
        try {
            val imageUrl = imageUri?.let { uploadToCloudinary(context, it) }
            val updatedCar = mapOf(
                "id" to carId,
                "plate_number" to plate_number,
                "phone_number" to phone_number,
                "vehicle_type" to vehicle_type,
                "driver_name" to driver_name,
                "imageUrl" to imageUrl
            )
            val ref = FirebaseDatabase.getInstance().getReference("Cars").child(carId)
            ref.setValue(updatedCar).await()
            fetchCar(context)
            withContext(Dispatchers.Main){
                Toast.makeText(context,"Car updated successfully",Toast.LENGTH_LONG).show()
                navController.navigate(ROUTE_VIEW_CARS)
            }

        }catch (e: Exception){
            withContext(Dispatchers.Main){
                Toast.makeText(context,"Car not updated",Toast.LENGTH_LONG).show()
            }
        }
        }
    }

    fun deleteCar(carId: String,context: Context){
        val ref = FirebaseDatabase.getInstance().getReference("Cars")
            .child(carId)
        ref.removeValue().addOnSuccessListener {
            _cars.removeAll{it.id == carId}
        }.addOnFailureListener{
            Toast.makeText(context,"Car not deleted",Toast.LENGTH_LONG).show()
        }

    }
}








