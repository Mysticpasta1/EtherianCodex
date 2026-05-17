package com.mystic.etheriancodex.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mystic.encoder.EncodedResult;
import com.mystic.encoder.OmniDecoder;
import com.mystic.encoder.OmniEncoder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.*;
import net.minecraft.server.level.ServerPlayer;

public class EtherianCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        OmniEncoder encoder = new OmniEncoder();
        OmniDecoder decoder = new OmniDecoder();
        dispatcher.register(Commands.literal("encrypt")
                .then(Commands.argument("recipient", EntityArgument.player())
                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(context -> {
                                    ServerPlayer sender = context.getSource().getPlayerOrException();
                                    ServerPlayer recipient = EntityArgument.getPlayer(context, "recipient");
                                    String message = StringArgumentType.getString(context, "message");
                                    EncodedResult encryptedMessage = encoder.encode(message);
                                    String encryptedString = encryptedMessage.toString();
                                    Style clickableStyle = Style.EMPTY
                                            .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/decrypt " + encryptedString))
                                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Click to decrypt")));
                                    Component encryptedComponent = Component.literal(encryptedString).setStyle(clickableStyle);
                                    MutableComponent senderMessage = Component.literal("You sent an encrypted message to ").append(recipient.getDisplayName()).append(": ");
                                    senderMessage.append(encryptedComponent);
                                    sender.sendSystemMessage(senderMessage);
                                    MutableComponent recipientMessage = Component.literal("You received an encrypted message from ").append(sender.getDisplayName()).append(": ");
                                    recipientMessage.append(encryptedComponent);
                                    recipient.sendSystemMessage(recipientMessage);

                                    return 1;
                                }))));

        dispatcher.register(Commands.literal("decrypt")
                .then(Commands.argument("message", StringArgumentType.greedyString())
                        .executes(context -> {
                            String message = StringArgumentType.getString(context, "message");

                            String decryptedMessage = decoder.decode(EncodedResult.deserialize(message));
                            context.getSource().getPlayerOrException().sendSystemMessage(Component.literal("Decrypted: " + decryptedMessage));
                            return 1;
                        })));
    }
}