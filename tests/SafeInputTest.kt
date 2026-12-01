package com.mrvisiontech.banglacalendar
import java.io.ByteArrayInputStream
fun main(){
    check(SafeInput.read(ByteArrayInputStream(byteArrayOf()), 8).isEmpty())
    val data = ByteArray(16384) { (it % 256).toByte() }
    check(SafeInput.read(ByteArrayInputStream(data), data.size).contentEquals(data))
    check(runCatching { SafeInput.read(ByteArrayInputStream(data), data.size-1) }.isFailure)
    check(runCatching { SafeInput.read(ByteArrayInputStream(data), 0) }.isFailure)
    check(SafeInput.read(ByteArrayInputStream("বাংলা".toByteArray()), 100).toString(Charsets.UTF_8)=="বাংলা")
    println("5 bounded-input checks PASS")
}
