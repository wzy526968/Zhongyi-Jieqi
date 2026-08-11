package com.jieqi.yangyang.security;

import java.security.Principal;

/** STOMP 连接主体（name = 用户ID） */
public class StompPrincipal implements Principal {

    private final String name;

    public StompPrincipal(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }
}
