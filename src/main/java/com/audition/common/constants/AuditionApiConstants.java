package com.audition.common.constants;

public enum AuditionApiConstants {

    REQUEST_PARAM_USER_ID("?userId={userId}"),
    REQUEST_PARAM_POST_ID("?postId={postId}");

    private final String value;

    AuditionApiConstants(final String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }
}