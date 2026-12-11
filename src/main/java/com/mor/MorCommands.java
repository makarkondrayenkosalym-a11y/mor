package com.mor;

import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class MorCommands {
    @SubscribeEvent
    public void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mor")
                .then(Commands.literal("summon").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    MorCompanion companion = MorMod.COMPANION.get().create(player.level());
                    if (companion == null) return 0;
                    companion.moveTo(player.getX() + 1.5D, player.getY(), player.getZ(), player.getYRot(), 0);
                    player.level().addFreshEntity(companion);
                    player.sendSystemMessage(Component.literal("МОР появился. Нажми по нему ПКМ, чтобы познакомиться."));
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("help").executes(context -> {
                    context.getSource().sendSuccess(() -> Component.literal("/mor summon — призвать МОР"), false);
                    return Command.SINGLE_SUCCESS;
                })));
    }
}
