package com.sachith.digitalwellbeing

import java.net.Socket
import java.io.BufferedReader
import java.io.File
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


	fun getHyprSocketPath(): String {
		val baseDir = File("/run/user/1000/hypr")

		val instanceDir = baseDir.listFiles()
		?.filter { it.isDirectory }
		?.maxByOrNull { it.lastModified() }
		?: throw RuntimeException("No Hyprland instance found")

		return "${instanceDir.absolutePath}/.socket2.sock"
	}

	fun listenEvents() {

		val socketPath = getHyprSocketPath()
		val address = UnixDomainSocketAddress.of(socketPath)
		val channel = SocketChannel.open(address)
		val buffer = ByteBuffer.allocate(1024)
		val applicationDetailsExtractor = ApplicationDetailsExtractor()
		val timeTracker = TimeTracker()
		val dataBaseHelper = DataBaseHelper()
		val block = BlockApp()

		while (true) {
			buffer.clear()
			val read = channel.read(buffer)
			if(read > 0){
				buffer.flip()
				val message = StandardCharsets.UTF_8.decode(buffer).toString()
				val appDetails = applicationDetailsExtractor.getAppDetails(message)
				if(appDetails != null){
					println("Appdetails:$appDetails")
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
					if(app.appName.contains("brave")){
					println("Name: ${app.appName}")
					println("Deatils: ${app.appDetails}")
					println("Message:${app.message}, Time: ${app.time}")
				}
					val time = timeTracker.getTimeString(app.time)
					// println("Time: $time")
					// println()
					val mes = app.message.lowercase()
					if(mes.contains("brave") &&  mes.contains("youtube") && app.time > 1000 * 60 * 3){
						block.blockWebsite("www.youtube.com",true);
						println("Block")
					}else{
						block.blockWebsite("www.youtube.com",false)
						println("UnBlock")
					}
				}
			}
		}
	}
}
