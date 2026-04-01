package com.shivaxdev.urlshortener.domain.models;

// Typed result for short URL access — lets the controller route to the correct error page
// instead of collapsing all failures into a single 404.
// PRIVATE is shown as NOT_FOUND externally to avoid leaking the existence of private keys.
public record AccessResult(Status status, ShortUrlDto dto) {

    public enum Status {
        SUCCESS,
        NOT_FOUND,
        EXPIRED,
        PRIVATE
    }

    public static AccessResult success(ShortUrlDto dto)  { return new AccessResult(Status.SUCCESS,   dto);  }
    public static AccessResult notFound()                 { return new AccessResult(Status.NOT_FOUND, null); }
    public static AccessResult expired()                  { return new AccessResult(Status.EXPIRED,   null); }
    public static AccessResult privateDenied()            { return new AccessResult(Status.PRIVATE,   null); }
}
