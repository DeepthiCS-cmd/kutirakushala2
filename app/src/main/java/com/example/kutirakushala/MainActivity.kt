package com.example.kutirakushala

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Business(
    var name: String,
    var skill: String,
    var location: String,
    var phone: String,
    var product: String,
    var wholesalePrice: Double,
    var availableUnits: Int,
    var teamPhotoUri: String? = null,
    var productPhotoUri: String? = null
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KutiraKushalaApp()
        }
    }
}

val bgColor = Color(0xFFE3F2FD)
val accent = Color(0xFF42A5F5)

@Composable
fun KutiraKushalaApp() {
    var screen by rememberSaveable { mutableStateOf(1) }
    val businesses = remember { mutableStateListOf<Business>() }

    when (screen) {
        1 -> WelcomeScreen { screen = 2 }
        2 -> ProfileScreen(businesses, { screen = 1 }, { screen = 3 })
        3 -> ProductCatalogScreen(businesses, { screen = 2 }, { screen = 4 })
        4 -> CapacityScreen(businesses, { screen = 3 }, { screen = 5 })
        5 -> DirectConnectScreen(businesses, { screen = 4 })
    }
}

@Composable
fun ScreenWrapper(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(35.dp))
        content()
    }
}

@Composable
fun WelcomeScreen(onNext: () -> Unit) {
    ScreenWrapper {
        Spacer(modifier = Modifier.height(100.dp))

        Text(
            "Kutira Kushala",
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = accent
        )

        Text("Micro-Factory Showcase")

        Spacer(modifier = Modifier.height(40.dp))

        Button(onClick = onNext) {
            Text("Start")
        }
    }
}

@Composable
fun ProfileScreen(
    businesses: MutableList<Business>,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    var teamPhotoUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var productPhotoUriString by rememberSaveable { mutableStateOf<String?>(null) }

    val teamPhotoUri = teamPhotoUriString?.let { Uri.parse(it) }
    val productPhotoUri = productPhotoUriString?.let { Uri.parse(it) }

    var isPickingProduct by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            if (isPickingProduct)
                productPhotoUriString = it.toString()
            else
                teamPhotoUriString = it.toString()
        }
    }

    var name by rememberSaveable { mutableStateOf("") }
    var skill by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var product by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }
    var capacity by rememberSaveable { mutableStateOf("") }

    ScreenWrapper {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                "Business Profile",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Team Photo")
            PhotoPickerCircle(teamPhotoUri) {
                isPickingProduct = false
                launcher.launch("image/*")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Product Photo")
            PhotoPickerBox(productPhotoUri) {
                isPickingProduct = true
                launcher.launch("image/*")
            }

            Spacer(modifier = Modifier.height(16.dp))

            CustomField(name, { name = it }, "Business Name")
            CustomField(skill, { skill = it }, "Skill Area")
            CustomField(location, { location = it }, "Location")
            CustomField(phone, { phone = it }, "Phone")
            CustomField(product, { product = it }, "Product")
            CustomField(price, { price = it }, "Wholesale Price")
            CustomField(capacity, { capacity = it }, "Weekly Capacity")

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val business = Business(
                        name,
                        skill,
                        location,
                        phone,
                        product,
                        price.toDoubleOrNull() ?: 0.0,
                        capacity.toIntOrNull() ?: 0,
                        teamPhotoUriString,
                        productPhotoUriString
                    )

                    if (businesses.isEmpty())
                        businesses.add(business)
                    else
                        businesses[0] = business
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Profile")
            }

            Spacer(modifier = Modifier.height(16.dp))

            NavigationButtons(onBack, onNext)
        }
    }
}

@Composable
fun PhotoPickerCircle(uri: Uri?, onClick: () -> Unit) {
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .size(130.dp)
            .clip(CircleShape)
            .clickable { onClick() },
        shape = CircleShape
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (uri != null) {
                val bitmap = BitmapFactory.decodeStream(
                    context.contentResolver.openInputStream(uri)
                )
                bitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Text("➕ Add")
            }
        }
    }
}

@Composable
fun PhotoPickerBox(uri: Uri?, onClick: () -> Unit) {
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .size(130.dp)
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (uri != null) {
                val bitmap = BitmapFactory.decodeStream(
                    context.contentResolver.openInputStream(uri)
                )
                bitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Text("📦 Add Product")
            }
        }
    }
}

@Composable
fun CustomField(value: String, onChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    )
}

@Composable
fun ProductCatalogScreen(
    businesses: List<Business>,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val context = LocalContext.current

    ScreenWrapper {
        Text("Product Catalog", fontSize = 26.sp)

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(businesses) { business ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        business.productPhotoUri?.let {
                            val bitmap = BitmapFactory.decodeStream(
                                context.contentResolver.openInputStream(
                                    Uri.parse(it)
                                )
                            )

                            bitmap?.let { img ->
                                Image(
                                    bitmap = img.asImageBitmap(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                )
                            }
                        }

                        Text(business.product, fontWeight = FontWeight.Bold)
                        Text("₹${business.wholesalePrice}")
                    }
                }
            }
        }

        NavigationButtons(onBack, onNext)
    }
}

@Composable
fun CapacityScreen(
    businesses: MutableList<Business>,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    ScreenWrapper {
        Text("Capacity Meter")

        LazyColumn(modifier = Modifier.weight(1f)) {
            itemsIndexed(businesses) { _, business ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(business.name)
                        Text("Ready for ${business.availableUnits} units")
                    }
                }
            }
        }

        NavigationButtons(onBack, onNext)
    }
}

@Composable
fun DirectConnectScreen(
    businesses: List<Business>,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    ScreenWrapper {
        Text("Direct Connect")

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(businesses) { business ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(business.name)
                        Text(business.location)

                        Button(onClick = {
                            val intent = Intent(Intent.ACTION_DIAL)
                            intent.data = Uri.parse("tel:${business.phone}")
                            context.startActivity(intent)
                        }) {
                            Text("Call Entrepreneur")
                        }
                    }
                }
            }
        }

        Button(onClick = onBack) {
            Text("Back")
        }
    }
}

@Composable
fun NavigationButtons(
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Button(onClick = onBack) {
            Text("Back")
        }

        Button(onClick = onNext) {
            Text("Next")
        }
    }
}