package com.example.pikkeru

import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.plugin.java.JavaPlugin
import org.bukkit.util.Vector
import kotlin.math.abs

class Pikkeru : JavaPlugin(),Listener{

    override fun onEnable() {
        server.pluginManager.registerEvents(this, this)
    }

    override fun onDisable() {

    }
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

    // どの面に対して掘るかを判定
    val blocks = mutableListOf<Block>()
    if (abs(dir.y) > abs(dir.x) && abs(dir.y) > abs(dir.z)) {
        // 上下方向に掘っている → 横3×奥行3
        for (x in -1..1) {
            for (z in -1..1) {
                val b = block.world.getBlockAt(block.x + x, block.y, block.z + z)
                blocks.add(b)
            }
        }
    } else {
        // 水平方向に掘っている → 横3×縦3
        for (x in -1..1) {
            for (y in -1..1) {
                val b = block.world.getBlockAt(block.x + x, block.y + y, block.z)
                blocks.add(b)
            }
        }
    }

    // ブロック破壊（壊したブロックを含む3×3）
    for (b in blocks) {
        if (b.type != Material.AIR) {
            b.breakNaturally(item)
        }
    }
}