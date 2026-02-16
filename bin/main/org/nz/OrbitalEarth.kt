package org.nz

import org.bukkit.plugin.java.JavaPlugin

class OrbitalEarth : JavaPlugin() {

    override fun onEnable() {
        // 注册事件监听器，实现地图边界环绕
        server.pluginManager.registerEvents(WorldWrapListener(), this)
    }

    override fun onDisable() {
        // Plugin shutdown logic
    }
}

