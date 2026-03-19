package com.sachith.digitalwellbeing

import java.net.Socket
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.UnixDomainSocketAddress
import java.nio.ByteBuffer
import java.nio.channels.SocketChannel
import java.nio.charset.StandardCharsets

class AppsListener{

	companion object{
		@JvmStatic
		fun main(args:Array<String>){
			AppsListener().listenEvents()
		}
	}


	fun listenEvents() {

		val socketPath = "/run/user/1000/hypr/59f9f2688ac508a0584d1462151195a6c4992f99_1773894795_1979108705/.socket2.sock"
		val address = UnixDomainSocketAddress.of(socketPath)
		val channel = SocketChannel.open(address)
		val buffer = ByteBuffer.allocate(1024)
		val applicationDetailsExtractor = ApplicationDetailsExtractor()
		val timeTracker = TimeTracker()
		val dataBaseHelper = DataBaseHelper()
		
		while (true) {
			buffer.clear()
			val read = channel.read(buffer)
			if(read > 0){
				buffer.flip()
				val message = StandardCharsets.UTF_8.decode(buffer).toString()
				val appDetails = applicationDetailsExtractor.getAppDetails(message)
				if(appDetails != null){
					val previousApp = timeTracker.getPreviousAppDetails()
					val timeUsed = timeTracker.getTimeUsed(appDetails)
					if(previousApp != null){
						var min = timeUsed / 60 
						val sec = timeUsed % 60
						dataBaseHelper.insertData(previousApp,timeUsed,previousApp.time,appDetails.time)
					}
				}
				val appList = dataBaseHelper.readData()
				for(app in appList){
					println("Name: ${app.appName}")
					println("Deatils: ${app.appDetails}")
					val time = timeTracker.getTimeString(app.time)
					println("Time: $time")
					println()
				}
			}
		}
	}
}
