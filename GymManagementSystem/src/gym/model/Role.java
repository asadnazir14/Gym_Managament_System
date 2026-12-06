package gym.model;

/** User roles. Each role decides which features are available. */
public enum Role {
    ADMIN(true),
    TRAINER(false);

    private final boolean canModifyMembers;

    Role(boolean canModifyMembers) {
        this.canModifyMembers = canModifyMembers;
    }

    public boolean canModifyMembers() {
        return canModifyMembers;
    }
}
