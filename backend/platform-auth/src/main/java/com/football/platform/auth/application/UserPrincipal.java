package com.football.platform.auth.application;

import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String username;
    private final String nickname;
    private final String membershipLevel;
    private final boolean enabled;

    public UserPrincipal(Long id, String username, String nickname, String membershipLevel, boolean enabled) {
        this.id = id;
        this.username = username;
        this.nickname = nickname;
        this.membershipLevel = membershipLevel;
        this.enabled = enabled;
    }

    public Long getId() {
        return id;
    }

    public String getNickname() {
        return nickname;
    }

    public String getMembershipLevel() {
        return membershipLevel == null ? MembershipLevel.FREE : membershipLevel;
    }

    public boolean isMember() {
        return MembershipLevel.rank(getMembershipLevel()) >= MembershipLevel.rank(MembershipLevel.MEMBER);
    }

    public boolean isPremium() {
        return MembershipLevel.rank(getMembershipLevel()) >= MembershipLevel.rank(MembershipLevel.PREMIUM);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return enabled;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}