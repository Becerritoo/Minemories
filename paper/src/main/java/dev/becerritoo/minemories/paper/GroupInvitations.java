package dev.becerritoo.minemories.paper;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** 主线程内的一次性授权。确认和撤回只对打开菜单时的那份邀请有效。 */
final class GroupInvitations {
    record Invitation(UUID host, long until, boolean accepted) { }
    private final Map<UUID, Invitation> byGuest = new HashMap<>();

    Invitation current(UUID guest, long now) {
        var entry = byGuest.get(guest);
        return entry != null && entry.until() > now ? entry : null;
    }

    boolean invite(UUID host, UUID guest, long now) {
        if (host.equals(guest) || current(guest, now) != null) return false;
        byGuest.put(guest, new Invitation(host, now + 60_000, false));
        return true;
    }

    boolean accept(UUID guest, Invitation expected, long now) {
        if (expected == null || expected.accepted() || current(guest, now) != expected) return false;
        byGuest.put(guest, new Invitation(expected.host(), expected.until(), true));
        return true;
    }

    boolean decline(UUID guest, Invitation expected) {
        if (expected == null || byGuest.get(guest) != expected) return false;
        byGuest.remove(guest);
        return true;
    }

    Set<UUID> consume(UUID host, long now) {
        Set<UUID> guests = new HashSet<>();
        byGuest.entrySet().removeIf(entry -> {
            var invite = entry.getValue();
            if (invite.until() <= now) return true;
            if (!invite.host().equals(host)) return false;
            if (invite.accepted()) guests.add(entry.getKey());
            return true;
        });
        return guests;
    }

    void quit(UUID id) {
        byGuest.remove(id);
        byGuest.values().removeIf(invite -> invite.host().equals(id));
    }
}
