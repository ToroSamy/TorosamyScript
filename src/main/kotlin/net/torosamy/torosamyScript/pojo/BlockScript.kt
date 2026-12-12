package net.torosamy.torosamyScript.pojo

import org.bukkit.Location


class BlockScript{
    val commandGroup: CommandGroup
    
    val location: Location
    
    constructor(commandGroup: CommandGroup, location: Location){
        this.location = location
        this.commandGroup = commandGroup
    }
}