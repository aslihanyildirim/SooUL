package com.example.sooul.data.remote

import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody

class MockInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val uri = chain.request().url().toString()

        val jsonResponse = when {
            uri.contains("therapists") -> THERAPISTS_JSON
            uri.contains("appointments") -> """
                {
                  "localId": 0,
                  "userId": 0,
                  "therapistId": 0,
                  "therapistName": "SooUL Uzmanı",
                  "date": "sync",
                  "time": "sync",
                  "format": "Online",
                  "isSynced": true
                }
            """.trimIndent()
            else -> "[]"
        }

        val mediaType = MediaType.parse("application/json")
        val responseBody = ResponseBody.create(mediaType, jsonResponse)

        return Response.Builder()
            .code(200)
            .message("OK")
            .request(chain.request())
            .protocol(Protocol.HTTP_1_1)
            .body(responseBody)
            .addHeader("content-type", "application/json")
            .build()
    }

    private companion object {
        val THERAPISTS_JSON = """
            [
              {
                "id": "1",
                "name": "Dr. Deniz Acar",
                "specialty": "Klinik psikoloji ve travma terapisi",
                "rating": 4.9,
                "imageUrl": "",
                "supportTips": "Zorlayıcı anlarda önce bedeni sakinleştir: nefes, su ve güvenli bir yer.",
                "isBooked": false,
                "appointmentDate": null
              },
              {
                "id": "2",
                "name": "Uzm. Psk. Elif Saran",
                "specialty": "Bilişsel davranışçı terapi ve kaygı",
                "rating": 4.8,
                "imageUrl": "",
                "supportTips": "Düşünceyi yakala, kanıtı ara, daha dengeli bir cümle kur.",
                "isBooked": false,
                "appointmentDate": null
              },
              {
                "id": "3",
                "name": "Dr. Mert Kaya",
                "specialty": "Aile danışmanlığı ve çift terapisi",
                "rating": 4.7,
                "imageUrl": "",
                "supportTips": "İlişkide önce duyulmak, sonra çözüm aramak iyileştirir.",
                "isBooked": false,
                "appointmentDate": null
              },
              {
                "id": "4",
                "name": "Uzm. Psk. Selin Ergin",
                "specialty": "Çocuk ve ergen psikolojisi",
                "rating": 4.9,
                "imageUrl": "",
                "supportTips": "Duygu, davranışın altındaki ihtiyacı gösterir; önce ihtiyacı dinle.",
                "isBooked": false,
                "appointmentDate": null
              },
              {
                "id": "5",
                "name": "Dr. Bora Yıldız",
                "specialty": "Bağımlılık danışmanlığı",
                "rating": 4.6,
                "imageUrl": "",
                "supportTips": "Değişim büyük kararlarla değil, tekrar eden küçük seçimlerle başlar.",
                "isBooked": false,
                "appointmentDate": null
              },
              {
                "id": "6",
                "name": "Uzm. Psk. Nehir Demir",
                "specialty": "Farkındalık ve stres yönetimi",
                "rating": 4.8,
                "imageUrl": "",
                "supportTips": "Anda kalmak zihni susturmak değil, olanı fark etmektir.",
                "isBooked": false,
                "appointmentDate": null
              },
              {
                "id": "7",
                "name": "Dr. Ece Arman",
                "specialty": "EMDR ve yas danışmanlığı",
                "rating": 4.9,
                "imageUrl": "",
                "supportTips": "Yas dalgalar halinde gelir; dalga geçene kadar kendine tutunacak şeyler seç.",
                "isBooked": false,
                "appointmentDate": null
              },
              {
                "id": "8",
                "name": "Uzm. Psk. Arda Güneş",
                "specialty": "Depresyon ve öz şefkat",
                "rating": 4.7,
                "imageUrl": "",
                "supportTips": "Enerjin azsa hedefi küçült; küçük hedef de gerçek ilerlemedir.",
                "isBooked": false,
                "appointmentDate": null
              }
            ]
        """.trimIndent()
    }
}
