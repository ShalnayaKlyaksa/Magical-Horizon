package ru.magical_horizon.common.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.network.ModNetwork;
import ru.magical_horizon.common.research.PlayerKnowledgeSavedData;

import java.util.Locale;


@Mod.EventBusSubscriber(modid = MagicalHorizon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MagicalHorizonCommands {
    private MagicalHorizonCommands() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mh")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("tc")
                        .then(Commands.literal("aspect")
                                .then(Commands.literal("give")
                                        .then(Commands.argument("aspect", StringArgumentType.word())
                                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                        java.util.stream.Stream.concat(
                                                                java.util.stream.Stream.of("all"),
                                                                AspectRegistryManager.server().values().stream()
                                                                        .map(definition -> definition.id().getPath())
                                                        ), builder
                                                ))
                                                .then(Commands.argument("player", EntityArgument.player())
                                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                                .executes(MagicalHorizonCommands::giveAspect))))))));
    }

    private static int giveAspect(CommandContext<CommandSourceStack> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        String requested = StringArgumentType.getString(context, "aspect");
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        int amount = IntegerArgumentType.getInteger(context, "amount");
        PlayerKnowledgeSavedData data = PlayerKnowledgeSavedData.get(player);
        PlayerKnowledgeSavedData.PlayerKnowledge knowledge = data.knowledge(player);

        if (requested.equalsIgnoreCase("all")) {
            AspectRegistryManager.server().values().forEach(definition -> knowledge.addAspectPool(definition.id(), amount));
            data.setDirty();
            ModNetwork.sendKnowledge(player);
            context.getSource().sendSuccess(() -> Component.literal("Выдано " + amount + " всех аспектов игроку "
                    + player.getGameProfile().getName()), true);
            return AspectRegistryManager.server().values().size();
        }

        ResourceLocation id = parseAspect(requested);
        if (id == null || AspectRegistryManager.server().get(id).isEmpty()) {
            context.getSource().sendFailure(Component.literal("Аспект не существует: " + requested));
            return 0;
        }
        knowledge.addAspectPool(id, amount);
        data.setDirty();
        ModNetwork.sendKnowledge(player);
        context.getSource().sendSuccess(() -> Component.literal("Выдано " + amount + " " + id.getPath()
                + " игроку " + player.getGameProfile().getName()), true);
        return amount;
    }

    private static ResourceLocation parseAspect(String value) {
        String normalized = value.toLowerCase(Locale.ROOT);
        return normalized.indexOf(':') >= 0
                ? ResourceLocation.tryParse(normalized)
                : MagicalHorizon.id(normalized);
    }
}
