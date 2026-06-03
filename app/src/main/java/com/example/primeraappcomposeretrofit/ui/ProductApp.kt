package com.example.primeraappcomposeretrofit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.primeraappcomposeretrofit.data.Product
import com.example.primeraappcomposeretrofit.data.RetrofitClient
import kotlinx.coroutines.launch

private sealed interface ProductUiState {
    data object Loading : ProductUiState
    data class Success(val products: List<Product>) : ProductUiState
    data class Error(val message: String) : ProductUiState
}

@Composable
fun ProductApp() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFFF8FAFC)
        ) {
            ProductScreen()
        }
    }
}

@Composable
private fun ProductScreen() {
    var uiState by remember { mutableStateOf<ProductUiState>(ProductUiState.Loading) }
    val scope = rememberCoroutineScope()

    fun loadProducts() {
        scope.launch {
            uiState = ProductUiState.Loading
            uiState = try {
                ProductUiState.Success(RetrofitClient.productApi.getProducts())
            } catch (exception: Exception) {
                ProductUiState.Error(exception.message ?: "No se pudo cargar la informacion")
            }
        }
    }

    LaunchedEffect(Unit) {
        loadProducts()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 22.dp)
    ) {
        Text(
            text = "Productos API",
            color = Color(0xFF111827),
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Datos cargados con Kotlin, Compose y Retrofit",
            color = Color(0xFF64748B),
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        when (val state = uiState) {
            ProductUiState.Loading -> LoadingContent()
            is ProductUiState.Success -> ProductList(products = state.products)
            is ProductUiState.Error -> ErrorContent(
                message = state.message,
                onRetry = ::loadProducts
            )
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Color(0xFF2563EB))
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Algo salio mal",
            color = Color(0xFF991B1B),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            color = Color(0xFF64748B),
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(18.dp))
        Button(onClick = onRetry) {
            Text(text = "Reintentar")
        }
    }
}

@Composable
private fun ProductList(products: List<Product>) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(products) { product ->
            ProductCard(product = product)
        }
    }
}

@Composable
private fun ProductCard(product: Product) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE0F2FE), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "#${product.id}",
                        color = Color(0xFF0369A1),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = product.name,
                    color = Color(0xFF111827),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val details = product.data
            if (!details.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                details.forEach { (key, value) ->
                    Text(
                        text = "${key.replaceFirstChar { it.uppercase() }}: $value",
                        color = Color(0xFF475569),
                        fontSize = 14.sp
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Sin detalles adicionales",
                    color = Color(0xFF94A3B8),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductCardPreview() {
    MaterialTheme {
        Surface(color = Color(0xFFF8FAFC)) {
            ProductCard(
                product = Product(
                    id = "1",
                    name = "Google Pixel 6 Pro",
                    data = mapOf(
                        "color" to "Cloudy White",
                        "capacity" to "128 GB"
                    )
                )
            )
        }
    }
}
