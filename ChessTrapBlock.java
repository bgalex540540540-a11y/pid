package com.nightmarechess.block;

import net.minecraft.block.Block;

/** The trapping itself is done in TrapManager, which checks what each player is standing on. */
public class ChessTrapBlock extends Block {
    public ChessTrapBlock(Settings settings) {
        super(settings);
    }
}
