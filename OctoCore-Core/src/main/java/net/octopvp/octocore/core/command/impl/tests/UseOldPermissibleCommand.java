package net.octopvp.octocore.core.command.impl.tests;

import org.bukkit.permissions.PermissibleBase;
import net.octopvp.commander.annotation.Command;
import net.octopvp.commander.annotation.Sender;
import net.octopvp.commander.bukkit.annotation.PlayerOnly;
import net.octopvp.octocore.common.util.CC;
import net.octopvp.octocore.core.command.CommandResult;
import net.octopvp.octocore.core.objects.OctoPermissible;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;

public class UseOldPermissibleCommand {

    private static final Field PERM_FIELD;
    static {
        Field field = null;
        try {
            Class<?> craftHumanEntity = Class.forName("org.bukkit.craftbukkit.entity.CraftHumanEntity");
            field = craftHumanEntity.getDeclaredField("perm");
            field.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            e.printStackTrace();
        }
        PERM_FIELD = field;
    }

    private PermissibleBase getPermissibleBase(Player player){
        if (PERM_FIELD == null) return null;
        try {
            return (PermissibleBase) PERM_FIELD.get(player);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private void setPermissibleBase(Player player, PermissibleBase base) {
        if (PERM_FIELD == null) return;
        try {
            PERM_FIELD.set(player, base);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
    
    @Command(name = "useoldpermissible")
    @PlayerOnly
    public CommandResult execute(@Sender Player sender) {
        PermissibleBase current = getPermissibleBase(sender);
        if (current instanceof OctoPermissible octoPerm) {
            //sender.setPermissibleBase(((OctoPermissible) sender.getPermissibleBase()).getOldPermissibleBase());
            setPermissibleBase(sender, octoPerm.getOldPermissibleBase());
            sender.sendMessage(CC.GREEN + "Done!");
        } else {
            sender.sendMessage(CC.RED + "Permissible isn't an OctoPermissible!");
        }
        return CommandResult.SUCCESS;
    }

    @Command(name = "delpermcache")
    @PlayerOnly
    public CommandResult cache(@Sender Player sender) {
        PermissibleBase current = getPermissibleBase(sender);
        if (current instanceof OctoPermissible) {
            current.recalculatePermissions();
            sender.sendMessage(CC.GREEN + "Done!");
        } else {
            sender.sendMessage(CC.RED + "Permissible isn't an OctoPermissible!");
        }
        return CommandResult.SUCCESS;
    }
}
