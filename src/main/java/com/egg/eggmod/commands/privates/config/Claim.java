// Claim.java - Модель данных привата
package com.egg.eggmod.commands.privates.config;

import java.util.ArrayList;
import java.util.List;

public class Claim {
    public int minX, minY, minZ;
    public int maxX, maxY, maxZ;
    public String name;
    public String ownerId;
    public String ownerName;
    public List<Member> members;

    public Claim() {
        this.members = new ArrayList<>();
    }

    public static class Member {
        public String id;
        public String name;

        public Member(String id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    public void addMember(String uuid, String name) {
        if (members == null) members = new ArrayList<>();
        for (Member m : members) {
            if (m.id.equals(uuid)) return;
        }
        members.add(new Member(uuid, name));
    }

    public boolean removeMember(String uuid) {
        if (members == null) return false;
        return members.removeIf(m -> m.id.equals(uuid));
    }

    public boolean isMember(String uuid) {
        if (members == null) return false;
        return members.stream().anyMatch(m -> m.id.equals(uuid));
    }

    public boolean isOwner(String uuid) {
        return uuid != null && uuid.equals(ownerId);
    }

    public boolean hasAccess(String uuid) {
        return isOwner(uuid) || isMember(uuid);
    }
}
