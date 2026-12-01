package com.ayush.myApp.dto;

public record AuthenticationResponse(String token, String tokenType, UserResponse user) {
}
