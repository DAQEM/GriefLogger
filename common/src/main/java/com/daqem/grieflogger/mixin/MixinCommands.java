package com.daqem.grieflogger.mixin;

import com.daqem.grieflogger.event.CommandEvent;
import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public class MixinCommands {

    @Inject(method = "performCommand(Lcom/mojang/brigadier/ParseResults;Ljava/lang/String;)V", at = @At("HEAD"))
    private void grieflogger$onPerformCommand(ParseResults<CommandSourceStack> parseResults, String command, CallbackInfo ci) {
        CommandEvent.performCommand(parseResults.getContext().getSource(), command);
    }
}
