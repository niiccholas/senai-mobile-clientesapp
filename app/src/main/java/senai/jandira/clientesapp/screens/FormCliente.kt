package senai.jandira.clientesapp.screens

import android.util.Patterns
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import retrofit2.await
import senai.jandira.clientesapp.model.Cliente
import senai.jandira.clientesapp.service.RetrofitFactory
import senai.jandira.clientesapp.ui.theme.MyTheme


//escrever "comp" gera automaticamente a fun composable
@OptIn(DelicateCoroutinesApi::class)
@Composable
fun FormCliente(navController: NavHostController?) {

    var nomeCliente by remember { mutableStateOf("") }
    var emailCliente by remember { mutableStateOf("") }

    // variáveis do estado para validar a entrada do usuário

    var isNomeError by remember {
        mutableStateOf(false)
    }

    var isEmailError by remember {
        mutableStateOf(!true)
    }

    fun validar(): Boolean{

        isNomeError = nomeCliente.isEmpty()
        isEmailError = !Patterns.EMAIL_ADDRESS.matcher(emailCliente).matches()
        return !isNomeError && !isEmailError
    }

    // Variável que vai exibir a caixa de diálogo
    var mostrarTelaSucesso by remember {
        mutableStateOf(false)
    }

    // Criar uma instância do RetrofitFactory
    val clienteApi = RetrofitFactory().getClientesService()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row (
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 10.dp)
        ){
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Ícone"
            )
            Text(
                text = "Novo Cliente",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 5.dp)
            )
        }
        OutlinedTextField(
            value = nomeCliente,
            onValueChange = { nome -> nomeCliente = nome },
            label = { Text(text = "Nome do cliente") },
            modifier = Modifier.fillMaxWidth(),
            supportingText = {


                if(isEmailError){
                    Text(text = "Nome do cliente é obrigatório")
                }else{

                }
            },
            isError = isNomeError,
            trailingIcon = {
                if(isNomeError){
                    Icon(imageVector = Icons.Default.Warning, contentDescription = "Erro")
                }
            }
        )

        OutlinedTextField(
            value = emailCliente,
            onValueChange = { email -> emailCliente = email },
            label = { Text(text = "Email do cliente") }, // Corrigido
            modifier = Modifier.fillMaxWidth(),
            supportingText = {

                if(isEmailError){
                    Text(text = "E-mail do cliente é obrigatório")
                }else{

                }
            },
            isError = isEmailError,
            trailingIcon = {
                if(isEmailError){
                    Icon(imageVector = Icons.Default.Warning, contentDescription = "Erro")
                }
            }
        )

        Button(
            onClick = {

                if(validar()){
                    //Criar um cliente com dados informados
                    val cliente = Cliente(
                        nome = nomeCliente,
                        email = emailCliente
                    )

                    // Requisição post para a API
                    GlobalScope.launch (Dispatchers.IO){
                        val novoCliente = clienteApi.gravar(cliente).await()
                        mostrarTelaSucesso = true
                    }
                }else{

                    println("***************** Os dados estão incorretos")
                }

            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp)
        ) {
            Text(text = "Gravar cliente")
        }

        //Estados são observáveis (programação reativa)
        // toda vez que o estado mudar, o android studio renderiza dnv
        // isso permite if's como este a seguir:
        if(mostrarTelaSucesso){

            AlertDialog(
                onDismissRequest = {},
                title = {Text(text = "Sucesso!!!")},
                text = { Text(text = "Cliente gerado com sucesso!")},
                confirmButton = {
                    Button(
                        onClick = {
                            navController!!.navigate("Home")
                        }
                    ){
                        Text(text = "OK")
                    }
                }
            )
        }
    }
}

// prev pra preview fun
//
@Preview(showBackground = true)
@Composable
private fun FormClientePreview() {

    MyTheme{
        FormCliente(null)
    }

}