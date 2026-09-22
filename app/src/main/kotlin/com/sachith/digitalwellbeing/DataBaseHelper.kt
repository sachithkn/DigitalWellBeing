package com.sachith.digitalwellbeing

import com.sachith.digitalwellbeing.models.AppDetails
import java.io.File
import java.sql.Connection
import java.sql.DriverManager
import java.text.SimpleDateFormat
import java.util.Calendar

class DataBaseHelper{

	val path = System.getProperty("user.home") + "/.local/share/DigitalwelBeing"
	var connection: Connection? = null
	val tableName = "usage"
	val columnId = "ID"
	val columnAppName ="APP_NAME"
	val columnAppDetails = "APP_DETAILS"
	val columnMessage = "APP_MESSAGE"
	val columnStartTime = "START_TIME"
	val columnEndTime = "END_TIME"
	val columnDuration = "DURATION"

	init{
		val dir = File(path)
		dir.mkdirs()
		connectToDB()
		createTable()
		//alterTable()
	}

	fun connectToDB(){
		val dbPath = "jdbc:sqlite:$path/timer.db"
		connection = DriverManager.getConnection(dbPath)
	}

	fun createTable(){
		val createTableQuery = """CREATE TABLE IF NOT EXISTS $tableName ($columnId INTEGER PRIMARY KEY AUTOINCREMENT,
		$columnAppName TEXT,
		$columnAppDetails TEXT,
		$columnEndTime DATE,
		$columnStartTime DATE,
		$columnDuration INTEGER)"""
		if(connection != null){
			connection!!.createStatement().execute(createTableQuery)
		}
	}

	fun alterTable(){
		val alterTableQuery = """ALTER TABLE $tableName ADD $columnMessage TEXT"""
		if(connection != null){
			connection!!.createStatement().execute(alterTableQuery)
		}
	}

	fun readData():List<AppDetails>{
		val appList = mutableListOf<AppDetails>()
		val columnTotal = "total"

		val cal = Calendar.getInstance();
		cal.set(Calendar.HOUR,0)
		cal.set(Calendar.MINUTE,0)
		cal.set(Calendar.SECOND,0)
		val time = cal.time.toString()

		val query = """SELECT $columnAppName,$columnAppDetails,$columnMessage,SUM($columnDuration) as $columnTotal FROM $tableName WHERE $columnStartTime > '$time' AND $columnMessage IS NOT NULL GROUP BY $columnAppName"""
		//val query = """SELECT $columnAppName,$columnAppDetails,SUM($columnDuration) as $columnTotal FROM $tableName GROUP BY $columnAppName"""
		if(connection != null){
			val result = connection!!.createStatement().executeQuery(query)
			while(result.next()){
				appList.add(
					AppDetails(
						result.getString(columnAppName),
						result.getString(columnAppDetails),
						result.getLong(columnTotal),
						result.getString(columnMessage)
					)
				)
			}
		}
		return appList
	}

	fun insertData(appDetails: AppDetails, time: Long, startTime: Long, endTime: Long){
		if(connection != null){
			val calStart = Calendar.getInstance()
			calStart.timeInMillis = startTime
			val startDate = calStart.time.toString()

			val calEnd = Calendar.getInstance()
			calEnd.timeInMillis = endTime
			val endDate = calEnd.time.toString()

			val duration = endTime - startTime
			val appName = appDetails.appName.replace("'","''");
			val mes = appDetails.appDetails.replace("'","''")
			val appDetails = appDetails.appDetails.replace("'","''")
			val insert = """
			INSERT INTO $tableName ($columnAppName, $columnAppDetails, $columnEndTime, $columnStartTime, $columnDuration,$columnMessage)
			VALUES ('$appName','$appDetails', '$endDate', '$startDate', '$duration','$mes')
			"""
			connection!!.createStatement().execute(insert)
		}	
	}
}

