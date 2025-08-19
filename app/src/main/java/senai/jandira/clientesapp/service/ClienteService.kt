package senai.jandira.clientesapp.service

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import senai.jandira.clientesapp.model.Cliente

// aqui diz quais os métodos que a api vai usar para o retrofit construir

interface ClienteService {

    @POST("clientes") // o clientes pois adiciona à base url (que o retrofit ja conhece)
    // anotação (@POST) é só uma forma de deixar claro o método pra cliente http
    // dois pontos e call para uma resposta que a requisição dá
    fun gravar(@Body cliente: Cliente): retrofit2.Call<Cliente>
    // lembrando que fun é como uma receita de bolo, depois o usuário só preenche o cliente

    @GET("clientes")
    fun exibirTodos(): retrofit2.Call<List<Cliente>> // retorna uma lista de clientes

    @PUT("clientes")
    fun atualizar(@Body cliente: Cliente): retrofit2.Call<Cliente>

    @HTTP(method = "DELETE", path = "clientes", hasBody = true) // template
    fun deletar(@Body cliente: Cliente): retrofit2.Call<Unit> // Unit é retorno vazio
    // para o retrofit identificar que o id da url vai sair como parametro, precisamos do @Path com o mesmo nome
    // No "id: Long", o nome pode ser qualquer um, até pq @Path("id") id: Long é uma sentença só

    @GET("clientes/{id}")
    fun exibirPorID(@Path("id") id: Long): retrofit2.Call<Cliente> // id: Long é argumento

}