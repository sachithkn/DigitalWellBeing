import java.net.Socket
import java.io.BufferedReader
import java.io.InputStreamReader

fun main(args:Array<String>){
	AppsListener().listenEvents()
}

class AppsListener{

	fun listenEvents() {

		val socket = Socket("unix-socket-path",12345)

		val reader = BufferedReader(
			InputStreamReader(socket.getInputStream())
		)

		while (true) {

			val event = reader.readLine()

			println("Event: $event")
		}
	}
}
