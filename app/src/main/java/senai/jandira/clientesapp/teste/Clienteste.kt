package senai.jandira.clientesapp.teste

import senai.jandira.clientesapp.model.Cliente
import senai.jandira.clientesapp.service.RetrofitFactory

fun main() {

    val c1 = Cliente(nome = "Sócrates", email = "socrates.dev@nicolas.com")

    val retrofit = RetrofitFactory().getClientesService()
    val cliente = retrofit.gravar(c1)

}