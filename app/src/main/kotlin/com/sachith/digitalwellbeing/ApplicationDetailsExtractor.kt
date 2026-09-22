package com.sachith.digitalwellbeing

import com.sachith.digitalwellbeing.models.AppDetails
import java.util.Calendar

class ApplicationDetailsExtractor{

	fun getAppDetails(message:String): AppDetails?{
		if(message.contains("activewindow")){
			val lines = message.split("\n")
			if(lines.isNotEmpty()){
				val listArray = lines[0].split(">>")
				val app = extractAppDetails(listArray)
				return splitAppDetails(app.split(","),message)
			}
		}
		return null
	}

	fun splitAppDetails(appArray:List<String>,message:String): AppDetails{
		var appName = ""
		var appDetails = ""
		for(i in appArray.indices){
			if(i == 0){
				appName = appArray[i]
			}else{
				appDetails += appArray[i]
			}
		}
		return AppDetails(appName,appDetails, Calendar.getInstance().timeInMillis,message)
	}

	fun extractAppDetails(listArray:List<String>):String{
		var app = ""
		for(i in listArray.indices){
			if(i > 0)
			app += listArray[i]
		}
		return app
	}

}
