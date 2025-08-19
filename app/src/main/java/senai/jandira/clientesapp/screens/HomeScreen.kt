package senai.jandira.clientesapp.screens

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import retrofit2.await
import senai.jandira.clientesapp.R
import senai.jandira.clientesapp.model.Cliente
import senai.jandira.clientesapp.service.ClienteService
import senai.jandira.clientesapp.service.RetrofitFactory
import senai.jandira.clientesapp.ui.theme.MyTheme

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {

    var navController = rememberNavController() // guarda nosso histórico de navegação

    Scaffold(
        topBar = {
        BarraDeTitulo()
    },
        bottomBar = {
             BarraDeNavegacao(navController)
         },
        floatingActionButton = {
             BotaoFlutuante(navController)
         }

        // é possivel colocar o content aqui também, mas fica mais fácil colocar dentro da chave

    ){ paddingValues ->  // em vez de colocar "paddingValues ->" e depois colocar ele dentro do padding da column, a gente pode só colocar "it" ali no *

        // aqui é o content do scaffold, quando abre as chaves
        Column(modifier = Modifier
            .padding(paddingValues) // * padding values se nao o content vai ficar por cima dos outros componentes do scaffold
            .background(color = MaterialTheme.colorScheme.background)
            .fillMaxSize()
        ){

            //NavHost dentro do content
            NavHost( // NavHost vai mudando o conteúdo dentro (tela inicial, form do cliente, etc.)
                navController = navController,
                startDestination = "Home"
            ){
                composable(route = "Home") { TelaHome(paddingValues) } // definindo rota, quando se chamar Home, vai para a TelaHome
                composable(route = "Form") { FormCliente(navController) }
            }

        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraDeTitulo(modifier: Modifier = Modifier){
    TopAppBar(
        modifier = Modifier
            .fillMaxWidth()
            .padding(0.dp),
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary),
        title = {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(text = "Nicolas",  color = MaterialTheme.colorScheme.onPrimary)

                    Text(text = "nicolas@nicolas.com",  color = MaterialTheme.colorScheme.onPrimary)
                }
                Card(modifier = Modifier
                    .size(60.dp)
                    .padding(4.dp),shape = CircleShape) {
                    Image(
                        painter = painterResource(R.drawable.nicolas),
                        contentDescription = "foto de perfil",
                        contentScale = ContentScale.Crop
                    )
                }

            }
        }

    )
}

@Composable
fun BarraDeNavegacao(navController: NavHostController?){
    NavigationBar (
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ){
        NavigationBarItem(
            selected = false,
            onClick = {
                navController!!.navigate("Home")
            },
            icon = {
                Icon(imageVector = Icons.Default.Home,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    contentDescription = "Home")
            },
            label = {
                Text(text = "Home", color = MaterialTheme.colorScheme.onPrimary)
            }
        )

        NavigationBarItem(
            selected = false,
            onClick = {},
            icon = {
                Icon(imageVector = Icons.Default.Favorite,
                    contentDescription = "Favorites",
                    tint = MaterialTheme.colorScheme.onPrimary)
            },
            label = {
                Text(text = "Favorites", color = MaterialTheme.colorScheme.onPrimary)
            }
        )

        NavigationBarItem(
            selected = false,
            onClick = {},
            icon = {
                Icon(imageVector = Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = MaterialTheme.colorScheme.onPrimary)
            },
            label = {
                Text(text = "Menu", color = MaterialTheme.colorScheme.onPrimary)
            }
        )
    }
}


@Composable
fun TelaHome(paddingValues: PaddingValues) {

    // Cria uma instância do RetrofitFactory
    var clienteApi = RetrofitFactory().getClientesService()

    // Cria uma variável de estado para armazenar a lista de clientes da Api
    var clientes by remember {
        mutableStateOf(listOf<Cliente>())
    }

    //LaunchedEffect dispara qnd a HomeScreen iniciar
    //Já o GlobalScope é "controlado", como em um botão
    LaunchedEffect(Dispatchers.IO){

        clientes = clienteApi.exibirTodos().await() // nosso "fetch"

    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Icon(imageVector = Icons.Default.AccountBox, contentDescription = "Icone da Lista de Clientes", tint = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Lista de clientes")
        }



        LazyColumn {
            itemsIndexed(clientes) { index, cliente ->
                ClienteCard(
                    cliente,
                    clienteApi,
                    onRemove = {
                        clientes = clientes.toMutableStateList().also {
                        it.removeAt(index)
                    }}
                )
            }
        }
    }
}

@Composable
fun BotaoFlutuante(navController: NavHostController?) {

    FloatingActionButton(
        onClick = {
            navController!!.navigate("Form")
        },
        containerColor = MaterialTheme.colorScheme.tertiary,
        contentColor = MaterialTheme.colorScheme.onTertiary
    ) {

        Icon(
            imageVector = Icons.Default.Add,
            tint = MaterialTheme.colorScheme.onTertiary,
            contentDescription = "botao adicionar"
        )

    }

}

@OptIn(DelicateCoroutinesApi::class)
@Composable
fun ClienteCard(cliente: Cliente, clienteApi: ClienteService?, onRemove: () -> Unit){


    var mostrarTelaConfirmar by remember {
        mutableStateOf(false)
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .padding(start = 8.dp, end = 8.dp, bottom = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row (modifier = Modifier
            .fillMaxSize()
            .padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically){

            Column {
                Text(text = cliente.nome, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(text = cliente.email, fontSize = 13.sp)
            }

            IconButton(

                onClick = {
                    mostrarTelaConfirmar = true

                }

            ) {

                Icon(imageVector = Icons.Default.Delete, contentDescription = "")

            }

        }

        if(mostrarTelaConfirmar){

            AlertDialog(
                onDismissRequest = {
                    mostrarTelaConfirmar = false
                },
                title = {Text(text = "Excluir")},
                text = { Text(text = "Isso excluirá o(a) cliente ${cliente.nome}. Confirmar?")},
                confirmButton = {
                    Button(
                        onClick = {

                            // Requisição deletar para a API
                            GlobalScope.launch (Dispatchers.IO){
                                val deletarCliente = clienteApi!!.deletar(cliente).await()
                                mostrarTelaConfirmar = false
                                onRemove()
                            }

                        }
                    ){
                        Text(text = "EXCLUIR")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            mostrarTelaConfirmar = false
                        }
                    ) {
                        Text(text = "CANCELAR")
                    }
                }
            )
        }
    }
}

//@Preview
//@Composable
//private fun ClienteCardPreview(){
//
//    MyTheme {
//        ClienteCard(Cliente(), null) { clientes.removeAt(index) }
//    }
//}

@Preview
@Composable
private fun BotaoFlutuantePreview(){
    MyTheme {
        BotaoFlutuante(null)
    }
}


@Preview
@Composable
private fun BarraDeTituloPreview(){
    MyTheme {
        BarraDeTitulo()
    }
}

@Preview
@Composable
private fun BarraDeNavegacaoPreview() {
    MyTheme {
        BarraDeNavegacao(null)
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenPreview() {
    MyTheme { // ativa temas para o homescreen
        HomeScreen()
    }
}