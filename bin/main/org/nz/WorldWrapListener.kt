package org.nz

import org.bukkit.Location
import org.bukkit.Particle
import org.bukkit.Sound
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerMoveEvent

/**
 * 当玩家接近当前世界的 WorldBorder 边缘时，在还没真正踩出边界前
 * 将其从另一侧“无缝”传送回来，并配合轻微粒子/音效做空间扭曲的感觉。
 */
class WorldWrapListener : Listener {

    // 玩家距离边界多少格以内开始触发环绕（越小越无感）
    private val triggerDistance = 1.5

    @EventHandler
    fun onPlayerMove(event: PlayerMoveEvent) {
        val from = event.from
        val to = event.to ?: return

        // 只处理同一世界的移动，且忽略已被取消的事件
        if (event.isCancelled || from.world != to.world) return

        val world = to.world
        val border = world.worldBorder

        val center = border.center
        val halfSize = border.size / 2.0

        val minX = center.x - halfSize
        val maxX = center.x + halfSize
        val minZ = center.z - halfSize
        val maxZ = center.z + halfSize

        var newX = to.x
        var newZ = to.z
        var wrapped = false

        // 计算到边界的距离，玩家在边界前 triggerDistance 范围内就预先进行环绕
        // X 方向
        val distToMinX = to.x - minX
        val distToMaxX = maxX - to.x
        if (distToMinX < triggerDistance || distToMaxX < triggerDistance) {
            val width = maxX - minX
            // 根据靠近哪一侧，直接映射到对侧边缘附近
            newX = if (distToMinX < distToMaxX) {
                // 靠近 minX，从 maxX 一侧出来
                maxX - (triggerDistance - distToMinX)
            } else {
                // 靠近 maxX，从 minX 一侧出来
                minX + (triggerDistance - distToMaxX)
            }
            wrapped = true
        }

        // Z 方向
        val distToMinZ = to.z - minZ
        val distToMaxZ = maxZ - to.z
        if (distToMinZ < triggerDistance || distToMaxZ < triggerDistance) {
            val depth = maxZ - minZ
            newZ = if (distToMinZ < distToMaxZ) {
                // 靠近 minZ，从 maxZ 一侧出来
                maxZ - (triggerDistance - distToMinZ)
            } else {
                // 靠近 maxZ，从 minZ 一侧出来
                minZ + (triggerDistance - distToMaxZ)
            }
            wrapped = true
        }

        if (!wrapped) return

        val player = event.player

        val newLocation = Location(
            world,
            newX,
            to.y,
            newZ,
            to.yaw,
            to.pitch
        )

        // 轻微视觉迷惑：在原位置和新位置各放一点粒子 + 低音量传送门音效
        // 数量和范围比较克制，避免太吵或太花
        world.spawnParticle(
            Particle.REVERSE_PORTAL,
            to.x,
            to.y + 1.0,
            to.z,
            40,
            0.5,
            0.8,
            0.5,
            0.05
        )

        world.playSound(
            to,
            Sound.BLOCK_PORTAL_TRAVEL,
            0.5f,
            1.2f
        )

        player.teleport(newLocation)

        world.spawnParticle(
            Particle.REVERSE_PORTAL,
            newLocation.x,
            newLocation.y + 1.0,
            newLocation.z,
            40,
            0.5,
            0.8,
            0.5,
            0.05
        )

        world.playSound(
            newLocation,
            Sound.BLOCK_PORTAL_TRAVEL,
            0.5f,
            0.9f
        )
    }
}


