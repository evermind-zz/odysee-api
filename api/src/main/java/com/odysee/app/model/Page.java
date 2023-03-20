package com.odysee.app.model;

import java.util.List;

import lombok.Getter;

public class Page {
    @Getter
    private final List<Claim> claims;
    @Getter
    private final boolean isLastPage;

    public Page(List<Claim> claims, boolean isLastPage) {
        this.claims = claims;
        this.isLastPage = isLastPage;
    }
}
