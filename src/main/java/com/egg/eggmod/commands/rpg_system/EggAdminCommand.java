package com.egg.eggmod.commands.rpg_system;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.commands.rpg_system.utils.ProgressionMath;
import com.egg.eggmod.networking.rpg_system.LevelUpPayload;
import com.egg.eggmod.networking.rpg_system.SyncDataPayload;
import com.egg.eggmod.networking.rpg_system.XpGainPayload;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class EggAdminCommand {

    // ДОБАВЛЕНЫ FARMING И TRADING
    private static final SuggestionProvider<CommandSourceStack> SKILL_SUGGESTIONS = (context, builder) ->
            SharedSuggestionProvider.suggest(new String[]{"mining", "combat", "fishing", "farming", "trading"}, builder);

    private static final SuggestionProvider<CommandSourceStack> MOB_SUGGESTIONS = (context, builder) ->
            SharedSuggestionProvider.suggestResource(
                    net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.keySet(), builder);

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("eggadmin")
                .requires(source -> source.hasPermission(2))

                // --- GLOBAL XP ---
                .then(Commands.literal("xp")
                        .then(Commands.literal("add")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                .executes(ctx -> modifyGlobalXp(ctx, 1))
                                        )
                                )
                        )
                        .then(Commands.literal("remove")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                .executes(ctx -> modifyGlobalXp(ctx, -1))
                                        )
                                )
                        )
                )

                // --- SKILLS ---
                .then(Commands.literal("skill")
                        .then(Commands.literal("add")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("skill", StringArgumentType.word())
                                                .suggests(SKILL_SUGGESTIONS)
                                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                        .executes(ctx -> modifySkillXp(ctx, 1))
                                                )
                                        )
                                )
                        )
                        .then(Commands.literal("remove")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("skill", StringArgumentType.word())
                                                .suggests(SKILL_SUGGESTIONS)
                                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                        .executes(ctx -> modifySkillXp(ctx, -1))
                                                )
                                        )
                                )
                        )
                )

                // --- BESTIARY ---
                .then(Commands.literal("bestiary")
                        .then(Commands.literal("add")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("mobId", ResourceLocationArgument.id())
                                                .suggests(MOB_SUGGESTIONS)
                                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                        .executes(ctx -> modifyMobKills(ctx, 1))
                                                )
                                        )
                                )
                        )
                        .then(Commands.literal("remove")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("mobId", ResourceLocationArgument.id())
                                                .suggests(MOB_SUGGESTIONS)
                                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                        .executes(ctx -> modifyMobKills(ctx, -1))
                                                )
                                        )
                                )
                        )
                )
        );
        
        // ========== УНИФИЦИРОВАННЫЕ КОМАНДЫ /eggadmin ==========
        registerUnifiedCommands(dispatcher);
    }
    
    // ========== РЕГИСТРАЦИЯ УНИФИЦИРОВАННЫХ КОМАНД ==========
    
    private static void registerUnifiedCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        // /eggadmin rpg - управление RPG системой
        dispatcher.register(Commands.literal("eggadmin")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("rpg")
                        .then(Commands.literal("xp")
                                .then(Commands.literal("add")
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                        .executes(ctx -> modifyGlobalXp(ctx, 1)))))
                                .then(Commands.literal("remove")
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                        .executes(ctx -> modifyGlobalXp(ctx, -1)))))
                        )
                        .then(Commands.literal("skill")
                                .then(Commands.literal("add")
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .then(Commands.argument("skill", StringArgumentType.word())
                                                        .suggests(SKILL_SUGGESTIONS)
                                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                                .executes(ctx -> modifySkillXp(ctx, 1)))))
                                .then(Commands.literal("remove")
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .then(Commands.argument("skill", StringArgumentType.word())
                                                        .suggests(SKILL_SUGGESTIONS)
                                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                                .executes(ctx -> modifySkillXp(ctx, -1)))))
                        )
                        .then(Commands.literal("bestiary")
                                .then(Commands.literal("add")
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .then(Commands.argument("mobId", ResourceLocationArgument.id())
                                                        .suggests(MOB_SUGGESTIONS)
                                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                                .executes(ctx -> modifyMobKills(ctx, 1)))))
                                .then(Commands.literal("remove")
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .then(Commands.argument("mobId", ResourceLocationArgument.id())
                                                        .suggests(MOB_SUGGESTIONS)
                                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                                .executes(ctx -> modifyMobKills(ctx, -1))))))
                        )
                )
        ))));
    }

    // --- ЛОГИКА ---

    private static int modifyGlobalXp(CommandContext<CommandSourceStack> context, int multiplier) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "target");
        int amount = IntegerArgumentType.getInteger(context, "amount");
        int finalChange = amount * multiplier;

        PlayerProgression p = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);

        long current = p.getEggXp();
        int oldLevel = ProgressionMath.getEggLevel(current);

        if (current + finalChange < 0) {
            p.setEggXp(0);
        } else {
            p.addEggXp(finalChange);
        }

        int newLevel = ProgressionMath.getEggLevel(p.getEggXp());
        if (newLevel > oldLevel) {
            PacketDistributor.sendToPlayer(player, new LevelUpPayload(newLevel, "Общий Уровень"));
            player.setHealth(player.getMaxHealth());
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0f, 1.0f);
        }

        updatePlayerState(player, p);
        if (multiplier > 0) {
            PacketDistributor.sendToPlayer(player, new XpGainPayload(amount, p.getEggXp()));
        }

        String action = multiplier > 0 ? "§aВыдано" : "§cОтнято";
        context.getSource().sendSuccess(() -> Component.literal(action + " " + amount + " Global XP игроку " + player.getName().getString()), true);
        return 1;
    }

    private static int modifySkillXp(CommandContext<CommandSourceStack> context, int multiplier) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "target");
        String skill = StringArgumentType.getString(context, "skill");
        int amount = IntegerArgumentType.getInteger(context, "amount");
        int finalChange = amount * multiplier;

        PlayerProgression p = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);

        long currentXp = p.getSkillXpMap().getOrDefault(skill, 0L);

        // ВАЖНО: Разделение логики уровней
        int oldLevel;
        if ("trading".equals(skill)) {
            oldLevel = ProgressionMath.getTradingLevel(currentXp);
        } else {
            oldLevel = ProgressionMath.getSkillLevel(currentXp);
        }

        if (currentXp + finalChange < 0) {
            p.addSkillXp(skill, -currentXp);
        } else {
            p.addSkillXp(skill, finalChange);
        }

        long newXp = p.getSkillXpMap().getOrDefault(skill, 0L);
        int newLevel;
        if ("trading".equals(skill)) {
            newLevel = ProgressionMath.getTradingLevel(newXp);
        } else {
            newLevel = ProgressionMath.getSkillLevel(newXp);
        }

        if (newLevel > oldLevel) {
            // "mining" -> "Mining", "trading" -> "Trading"
            String skillName = skill.substring(0, 1).toUpperCase() + skill.substring(1);

            // Если навык Торговли, то там названия "Навык Торговли" (по-русски)
            String displayName = switch (skill) {
                case "trading" -> "Навык Торговли";
                case "farming" -> "Навык Фермерства";
                case "mining" -> "Навык Майнинга";
                case "combat" -> "Навык Боя";
                case "fishing" -> "Навык Рыбалки";
                default -> "Навык " + skillName;
            };

            ProgressionMath.checkAndRewardSkillLevelUp(player, p, oldLevel, newLevel, displayName);

            // Спец. логика для Торговли (слоты)
            if ("trading".equals(skill) && newLevel % 2 == 0) {
                int slots = ProgressionMath.getTradingSlots(newLevel);
                player.sendSystemMessage(Component.literal("§6[Торговля] §eВы получили новый слот для магазина! Теперь слотов: " + slots));
            }
        }

        updatePlayerState(player, p);

        String action = multiplier > 0 ? "§aВыдано" : "§cОтнято";
        context.getSource().sendSuccess(() -> Component.literal(action + " " + amount + " XP навыку " + skill + " игроку " + player.getName().getString()), true);
        return 1;
    }

    private static int modifyMobKills(CommandContext<CommandSourceStack> context, int multiplier) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "target");
        ResourceLocation mobLoc = ResourceLocationArgument.getId(context, "mobId");
        int amount = IntegerArgumentType.getInteger(context, "amount");
        String mobId = mobLoc.toString();

        PlayerProgression p = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        Map<String, Integer> killsMap = p.getMobKillsMap();

        int oldKills = killsMap.getOrDefault(mobId, 0);
        int oldBestiaryLvl = ProgressionMath.getBestiaryLevel(oldKills);

        if (multiplier > 0) {
            killsMap.merge(mobId, amount, Integer::sum);
        } else {
            int current = killsMap.getOrDefault(mobId, 0);
            int newValue = Math.max(0, current - amount);
            if (newValue == 0) killsMap.remove(mobId);
            else killsMap.put(mobId, newValue);
        }

        int newKills = killsMap.getOrDefault(mobId, 0);
        int newBestiaryLvl = ProgressionMath.getBestiaryLevel(newKills);

        if (newBestiaryLvl > oldBestiaryLvl) {
            int totalReward = 0;
            for (int lvl = oldBestiaryLvl + 1; lvl <= newBestiaryLvl; lvl++) {
                totalReward += (lvl == 25) ? 100 : 20;
            }

            ProgressionMath.addGlobalXpWithCheck(player, p, totalReward);

            player.sendSystemMessage(Component.literal("§dБестиарий " + mobId + ": Уровень " + newBestiaryLvl + "! §a+" + totalReward + " Global XP"));
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5f, 1.0f);
        }

        updatePlayerState(player, p);

        String action = multiplier > 0 ? "§aДобавлено" : "§cОтнято";
        context.getSource().sendSuccess(() -> Component.literal(action + " " + amount + " убийств моба " + mobId + " игроку " + player.getName().getString()), true);
        return 1;
    }

    private static void updatePlayerState(ServerPlayer player, PlayerProgression p) {
        PacketDistributor.sendToPlayer(player, new SyncDataPayload(
                p.getEggXp(),
                p.getSkillXpMap() != null ? p.getSkillXpMap() : new HashMap<>(),
                p.getMobKillsMap() != null ? p.getMobKillsMap() : new HashMap<>()
        ));
        player.refreshDisplayName();
    }
}
