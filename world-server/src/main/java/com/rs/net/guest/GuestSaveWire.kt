package com.rs.net.guest

import java.io.DataInputStream
import java.io.EOFException
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets.UTF_8

/**
 * Byte format of the guest save link: a second connection on the host's game port that
 * carries a joining player's save to the host and streams every save back to them.
 */
object GuestSaveWire {
    const val TYPE = 16
    const val VERSION = 1
    const val MAX_BYTES = 8 * 1024 * 1024
    private const val MAX_NAME_BYTES = 64

    const val ACCEPTED = 0
    const val BAD_VERSION = 1
    const val BAD_NAME = 2
    const val HOST_CHARACTER = 3
    const val IN_USE = 4
    const val OWNER_NAME = 5
    const val BAD_SAVE = 6
    const val TOO_LARGE = 7

    sealed interface UploadParse {
        data object NeedMore : UploadParse
        data class Rejected(val status: Int) : UploadParse
        data class Complete(val version: Int, val username: String, val json: String, val consumed: Int) : UploadParse
    }

    /** The guest's opening message, starting with the connection type byte. */
    fun encodeUpload(username: String, json: String): ByteArray {
        val name = username.toByteArray(UTF_8)
        val save = json.toByteArray(UTF_8)
        return ByteBuffer.allocate(1 + 1 + 4 + name.size + 4 + save.size)
            .put(TYPE.toByte()).put(VERSION.toByte())
            .putInt(name.size).put(name)
            .putInt(save.size).put(save)
            .array()
    }

    /** Parses an upload from its version byte (the type byte was already read). */
    fun parseUpload(bytes: ByteArray, offset: Int, length: Int): UploadParse {
        val buffer = ByteBuffer.wrap(bytes, offset, length)
        if (buffer.remaining() < 1) return UploadParse.NeedMore
        val version = buffer.get().toInt() and 0xff
        if (version != VERSION) return UploadParse.Rejected(BAD_VERSION)
        if (buffer.remaining() < 4) return UploadParse.NeedMore
        val nameLength = buffer.getInt()
        if (nameLength !in 1..MAX_NAME_BYTES) return UploadParse.Rejected(BAD_NAME)
        if (buffer.remaining() < nameLength) return UploadParse.NeedMore
        val name = ByteArray(nameLength).also(buffer::get)
        if (buffer.remaining() < 4) return UploadParse.NeedMore
        val saveLength = buffer.getInt()
        if (saveLength < 0 || saveLength > MAX_BYTES) return UploadParse.Rejected(TOO_LARGE)
        if (buffer.remaining() < saveLength) return UploadParse.NeedMore
        val save = ByteArray(saveLength).also(buffer::get)
        return UploadParse.Complete(version, String(name, UTF_8), String(save, UTF_8), buffer.position() - offset)
    }

    fun encodeFrame(json: String): ByteArray {
        val save = json.toByteArray(UTF_8)
        return ByteBuffer.allocate(4 + save.size).putInt(save.size).put(save).array()
    }

    /** Reads one pushed save, or returns null when the host closed the link cleanly. */
    fun readFrame(input: DataInputStream): String? {
        val length = try {
            input.readInt()
        } catch (_: EOFException) {
            return null
        }
        if (length < 0 || length > MAX_BYTES) throw IOException("Save frame of $length bytes is out of range")
        return String(ByteArray(length).also(input::readFully), UTF_8)
    }

    fun statusMessage(status: Int): String = when (status) {
        BAD_VERSION -> "The host is running a different version."
        BAD_NAME -> "That character name is not valid."
        HOST_CHARACTER -> "The host already has a character with that name."
        IN_USE -> "That character is already playing on the host."
        OWNER_NAME -> "Owner characters can't join another world."
        BAD_SAVE -> "Your save could not be read."
        TOO_LARGE -> "Your save is too large to send."
        else -> "The host refused the character."
    }
}
