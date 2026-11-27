package com.soy.common.oss.io

import com.soy.common.oss.exception.S3StorageException
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.channels.Channels
import java.nio.channels.WritableByteChannel
import java.util.function.Consumer

class OutputStreamDownloadSubscriber private constructor(
    private val channel: WritableByteChannel,
    private val allowAutoClose: Boolean,
) : Consumer<ByteBuffer>, AutoCloseable {
    override fun accept(buffer: ByteBuffer) {
        try {
            while (buffer.hasRemaining()) channel.write(buffer)
        } catch (e: Exception) {
            throw S3StorageException.form(e)
        }
    }

    override fun close() {
        if (allowAutoClose && channel.isOpen) channel.close()
    }

    companion object {
        @JvmStatic
        @JvmOverloads
        fun create(out: OutputStream, allowAutoClose: Boolean = false) =
            OutputStreamDownloadSubscriber(Channels.newChannel(out), allowAutoClose)

        @JvmStatic
        @JvmOverloads
        fun create(channel: WritableByteChannel, allowAutoClose: Boolean = false) =
            OutputStreamDownloadSubscriber(channel, allowAutoClose)
    }
}
