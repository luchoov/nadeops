package com.nadeops.app.data.local.preferences

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import java.io.InputStream
import java.io.OutputStream
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.protobuf.ProtoBuf

@OptIn(ExperimentalSerializationApi::class)
object UserPreferencesSerializer : Serializer<UserPreferencesProto> {
    override val defaultValue: UserPreferencesProto = UserPreferencesProto()

    override suspend fun readFrom(input: InputStream): UserPreferencesProto = try {
        val bytes = input.readBytes()
        if (bytes.isEmpty()) {
            defaultValue
        } else {
            ProtoBuf.decodeFromByteArray(UserPreferencesProto.serializer(), bytes)
        }
    } catch (exception: SerializationException) {
        throw CorruptionException("Cannot read user preferences proto.", exception)
    }

    override suspend fun writeTo(t: UserPreferencesProto, output: OutputStream) {
        output.write(ProtoBuf.encodeToByteArray(UserPreferencesProto.serializer(), t))
    }
}
