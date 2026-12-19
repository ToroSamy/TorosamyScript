package net.torosamy.torosamyScript.utils

import net.torosamy.torosamyScript.TorosamyScript
import net.torosamy.torosamyScript.listener.JoinEventListener
import net.torosamy.torosamyScript.listener.QuitEventListener
import net.torosamy.torosamyScript.listener.SwapHandEventListener
import net.torosamy.torosamyScript.listener.TriggerScriptListener


object ListenerUtil {
    private val joinEventListener = JoinEventListener()
    
    private val quitEventListener = QuitEventListener()
    
    private val triggerScriptListener = TriggerScriptListener()

    private val swapHandEventListener = SwapHandEventListener()

    fun registerListener() {
        TorosamyScript.instance.server.pluginManager.registerEvents(joinEventListener, TorosamyScript.instance)

        TorosamyScript.instance.server.pluginManager.registerEvents(quitEventListener, TorosamyScript.instance)

        TorosamyScript.instance.server.pluginManager.registerEvents(triggerScriptListener, TorosamyScript.instance)

        TorosamyScript.instance.server.pluginManager.registerEvents(swapHandEventListener, TorosamyScript.instance)
    }
}