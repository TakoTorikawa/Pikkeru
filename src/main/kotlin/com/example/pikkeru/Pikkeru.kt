package com.example.pikkeru

import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.plugin.java.JavaPlugin
import org.bukkit.util.Vector

class Pikkeru : JavaPlugin(),Listener {

    override fun onEnable() {
        server.pluginManager.registerEvents(this, this)
        logger.info("MinerPlugin enabled")
    }

    override fun onDisable() {

    }

    @EventHandler
    fun onBlockBreak(event: BlockBreakEvent) {
        val player = event.player
        val block = event.block
        val item = player.inventory.itemInMainHand

        // ダイヤピッケルのみ発動
        if (item.type != Material.DIAMOND_PICKAXE) return

        // プレイヤーの視線ベクトル
        val dir: Vector = player.location.direction

        val x = dir.x
        val y = dir.y
        val z = dir.z

        val blocks = mutableListOf<Block>()

        // abs() を使わずにどの方向が一番強いかを判定
        val ax = if (x < 0) -x else x
        val ay = if (y < 0) -y else y
        val az = if (z < 0) -z else z

        if (ay > ax && ay > az) {
            // 上下方向（縦掘り） → 横3×奥行3
            for (dx in -1..1) {
                for (dz in -1..1) {
                    val b = block.world.getBlockAt(block.x + dx, block.y, block.z + dz)
                    blocks.add(b)
                }
            }
        } else {
            // 水平方向 → 横3×縦3
            for (dx in -1..1) {
                for (dy in -1..1) {
                    val b = block.world.getBlockAt(block.x + dx, block.y + dy, block.z)
                    blocks.add(b)
                }
            }
        }

        // 3×3 のブロックを破壊
        for (b in blocks) {
            if (b.type != Material.AIR && b != block) {
                b.breakNaturally(item)
            }
        }
    }
}