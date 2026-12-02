package com.example.productsapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun ProductApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val database = remember { ProductDatabase.getInstance(context.applicationContext) }
    val repository = remember { ProductRepository(database.productDao()) }

    NavHost(
        navController = navController,
        startDestination = "product_list"
    ) {
        composable("product_list") {
            val viewModel: ProductViewModel = viewModel(
                factory = ProductViewModelFactory(repository)
            )
            ProductListScreen(navController, viewModel)
        }

        composable(
            route = "product_detail/{productId}",
            arguments = listOf(
                navArgument("productId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: -1L
            val viewModel: ProductViewModel = viewModel(
                factory = ProductViewModelFactory(repository)
            )

            ProductDetailScreen(
                navController = navController,
                viewModel = viewModel,
                productId = productId
            )
        }
    }
}

@Composable
fun ProductDetailScreen(
    navController: NavController,
    viewModel: ProductViewModel,
    productId: Long
) {
    val isNewProduct = productId == -1L

    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("0.0") }
    var description by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("0") }
    var category by remember { mutableStateOf("") }

    val selectedProduct by viewModel.selectedProduct.collectAsState()

    LaunchedEffect(productId) {
        if (!isNewProduct) {
            viewModel.loadProduct(productId)
        }
    }

    LaunchedEffect(selectedProduct) {
        if (!isNewProduct && selectedProduct != null) {
            name = selectedProduct!!.name
            price = selectedProduct!!.price.toString()
            description = selectedProduct!!.description
            stock = selectedProduct!!.stock.toString()
            category = selectedProduct!!.category
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(onClick = { navController.popBackStack() }) {
            Text("Back")
        }

        Text(
            text = if (isNewProduct) "New Product" else "Product Details",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Name") }
        )

        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Price") }
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Description") }
        )

        OutlinedTextField(
            value = stock,
            onValueChange = { stock = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Stock") }
        )

        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Category") }
        )

        Spacer(modifier = Modifier.height(6.dp))

        if (isNewProduct) {
            Button(
                onClick = {
                    val updatedProduct = Product(
                        id = 0,
                        name = name,
                        price = price.toDoubleOrNull() ?: 0.0,
                        description = description,
                        stock = stock.toIntOrNull() ?: 0,
                        category = category
                    )
                    viewModel.addProduct(updatedProduct)
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add")
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val updatedProduct = Product(
                            id = productId,
                            name = name,
                            price = price.toDoubleOrNull() ?: 0.0,
                            description = description,
                            stock = stock.toIntOrNull() ?: 0,
                            category = category
                        )
                        viewModel.editProduct(updatedProduct)
                        navController.popBackStack()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Edit")
                }

                Button(
                    onClick = {
                        val product = Product(
                            id = productId,
                            name = name,
                            price = price.toDoubleOrNull() ?: 0.0,
                            description = description,
                            stock = stock.toIntOrNull() ?: 0,
                            category = category
                        )
                        viewModel.deleteProduct(product)
                        navController.popBackStack()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            }
        }
    }
}