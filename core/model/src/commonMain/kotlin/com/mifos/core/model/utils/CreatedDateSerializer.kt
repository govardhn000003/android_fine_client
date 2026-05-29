package com.mifos.core.model.utils

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive

object FlexibleDateSerializer : KSerializer<String?> {

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor(
            "FlexibleDateSerializer",
            PrimitiveKind.STRING,
        )

    override fun deserialize(
        decoder: Decoder,
    ): String? {

        val jsonDecoder = decoder as? JsonDecoder
            ?: return null

        val element = jsonDecoder.decodeJsonElement()

        return when (element) {

            is JsonPrimitive -> {
                element.contentOrNull
            }

            is JsonArray -> {

                val values = element.mapNotNull {
                    it.jsonPrimitive.contentOrNull
                }

                values.joinToString("-")
            }

            else -> null
        }
    }

    override fun serialize(
        encoder: Encoder,
        value: String?,
    ) {
        encoder.encodeString(value ?: "")
    }
}