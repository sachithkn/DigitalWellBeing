package com.sachith.digitalwellbeing

import com.sachith.digitalwellbeing.models.AppDetails

class TimeTracker{

	var previousApp:AppDetails? = null

	fun setPreviousAppDetails(appDetails: AppDetails){
		previousApp = appDetails
	}
	
	fun getPreviousAppDetails(): AppDetails?{
		return previousApp
	}

	fun getTimeUsed(appDetails: AppDetails): Long{
		val time = appDetails.time - (previousApp?.time ?: 0L)
		setPreviousAppDetails(appDetails)
		return time / 1000  
	}

	fun getTimeString(duration:Long):String{
		var time = ""
		var sec = duration / 1000
		var min = sec/60
		sec %= 60
		if(min > 60){
			val hour = min/60
			min %= 60
			time = "$hour hours $min min $sec sec"
		}else{
			time = "$min min $sec sec"
		}
		return time
	}
	
}
