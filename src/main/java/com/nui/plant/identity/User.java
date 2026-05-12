package com.nui.plant.identity;

public record User(String id, String username, String password, String role, String displayName) {
    public PublicView toPublic() {
        return new PublicView(id, username, role, displayName);
    }
    public record PublicView(String id, String username, String role, String displayName) {}
}
