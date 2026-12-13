package com.daqem.grieflogger.mixin;

import com.daqem.grieflogger.event.CommandEvent;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public class MixinCommands {

    // Knot's COMMAND_PERFORM event only passes the ParseBox.Result, which does not hold the source of the command.
    @Inject(method = "performCommand(Lnet/minecraft/commands/CommandSourceStack;Lnet/minecraft/commands/ParseBox$Result;Ljava/lang/String;)V", at = @At("HEAD"))
    private static void grieflogger$onPerformCommand(CommandSourceStack executionContext, ParseBox.Result command, String commandString, CallbackInfo ci) {
        CommandEvent.performCommand(executionContext, commandString);
    }
}
