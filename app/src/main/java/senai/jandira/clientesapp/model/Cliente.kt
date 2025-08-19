package senai.jandira.clientesapp.model

// cliente representa um único cliente
// dentro dos parenteses deve estar com os atributos
// os nomes dos atributos devem estar exatamente iguais ao da API, por conta do conversor de JSON para classe
// o conversor procura por nomes iguais
data class Cliente(
    val id: Long? = null, // Long é tipo inteiro
    // a interrogação é necessária para falar que o id pode ser nulo
    // o id precisa ser nulo pois ao cadastrar não sabemos o novo id
    val nome: String = "",
    val email: String = ""
)

// * Android Studio não faz requisições HTTP, apenas clientes HTTP como Postman ou Insomnia