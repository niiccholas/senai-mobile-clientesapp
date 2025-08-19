package senai.jandira.clientesapp.service

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create

// Arquivo responsável por criar a instância do Retrofit
// que converte JSON para classes no Kotlin

class RetrofitFactory {

    // var = pode mudar
    // val = imutável
    private val BASE_URL = "https://srv945707.hstgr.cloud/api/"

    private val retrofitFactory =
        Retrofit
            .Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    fun getClientesService(): ClienteService {
        return retrofitFactory.create(ClienteService::class.java)
    }

}

// o arquivo é o mesmo, apenas a BASE_URL muda