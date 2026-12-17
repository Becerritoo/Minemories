package dev.becerritoo.minemories.paper;

import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;

import java.lang.reflect.Method;
import java.util.logging.Logger;

/** 通过反射查询 AuthMe 登录状态，无需在编译时依赖该插件。 */
final class AuthMeBridge {
    private final boolean installed;
    private final Object api;
    private final Method isAuthenticated;

    AuthMeBridge(PluginManager plugins, Logger logger) {
        Object instance = null;
        Method check = null;
        var plugin = plugins.getPlugin("AuthMe");
        installed = plugin != null && plugin.isEnabled();
        if (installed) {
            try {
                Class<?> apiClass = plugin.getClass().getClassLoader().loadClass("fr.xephi.authme.api.v3.AuthMeApi");
                instance = apiClass.getMethod("getInstance").invoke(null);
                if (instance == null) throw new IllegalStateException("AuthMe API no disponible");
                check = apiClass.getMethod("isAuthenticated", Player.class);
            } catch (ReflectiveOperationException | LinkageError | RuntimeException exception) {
                logger.warning("AuthMe está instalado, pero su API no es compatible: "
                        + exception.getClass().getSimpleName());
            }
        }
        this.api = instance;
        this.isAuthenticated = check;
    }

    boolean isAuthenticated(Player player) {
        if (!installed) {
            return true;
        }
        if (api == null || isAuthenticated == null) return false;
        try {
            return Boolean.TRUE.equals(isAuthenticated.invoke(api, player));
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            return false;
        }
    }
}
