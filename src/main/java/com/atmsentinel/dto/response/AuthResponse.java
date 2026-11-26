package com.atmsentinel.dto.response;
public record AuthResponse(String token,String role,long userId,String displayName){}
