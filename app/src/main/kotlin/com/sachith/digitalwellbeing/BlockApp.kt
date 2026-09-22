package com.sachith.digitalwellbeing
import java.io.File

class BlockApp{

	// fun blockWebsite(domain:String,block:Boolean){
	// 	var uid = com.sun.security.auth.module.UnixSystem().gid
	// 	println("UID:$uid")
	// 	if(uid != 0L){
	// 		var command = "/usr/local/bin/manage_hosts.sh unblock $domain"
	// 		if(block){
	// 			command = "/usr/local/bin/manage_hosts.sh block $domain"
	// 		ProcessBuilder("pkexec","sh","-c",command).start()
	// 		}
	// 	}
	// }

	fun blockWebsite(domain: String, block: Boolean) {
	    val hostsFile = File("/etc/hosts")

	    val isCurrentlyBlocked = hostsFile.readLines().any {
		it.contains(domain) && !it.trim().startsWith("#")
	    }

	    // Already in desired state, do nothing
	    if (block == isCurrentlyBlocked) {
		println("$domain already ${if (block) "blocked" else "unblocked"}")
		return
	    }

	    val uid = com.sun.security.auth.module.UnixSystem().gid
	    println("UID: $uid")

	    val action = if (block) "block" else "unblock"
	    val command = "/usr/local/bin/manage_hosts.sh $action $domain"

	    if (uid == 0L) {
		ProcessBuilder("sh", "-c", command).start()
	    } else {
		ProcessBuilder("pkexec", "sh", "-c", command).start()
	    }
	}

}
