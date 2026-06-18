package com.football.platform.auth.application;

public final class MembershipLevel {

    public static final String FREE = "free";
    public static final String MEMBER = "member";
    public static final String PREMIUM = "premium";

    public static final String DEFAULT = FREE;

    private MembershipLevel() {
    }

    public static int rank(String level) {
        if (PREMIUM.equalsIgnoreCase(level)) {
            return 2;
        }
        if (MEMBER.equalsIgnoreCase(level)) {
            return 1;
        }
        return 0;
    }
}