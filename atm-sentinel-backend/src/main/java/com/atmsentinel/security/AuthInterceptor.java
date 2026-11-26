
package com.atmsentinel.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

 private final TokenService tokens;

 public AuthInterceptor(TokenService t) {
  this.tokens = t;
 }


 @Override
 public boolean preHandle(
         HttpServletRequest request,
         HttpServletResponse response,
         Object handler
 ) throws Exception {

  // Allow CORS preflight requests without JWT authentication
  if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
   return true;
  }

  String authorization = request.getHeader("Authorization");

  // Keep the rest of your existing code unchanged


  // Debug logs
  System.out.println("\n========== ATM SENTINEL AUTH DEBUG ==========");
  System.out.println("REQUEST METHOD: " + request.getMethod());
  System.out.println("REQUEST URI: " + request.getRequestURI());
  System.out.println("AUTH HEADER PRESENT: " + (authorization != null));

  // Check Bearer token
  if (authorization == null ||
          !authorization.startsWith("Bearer ")) {

   System.out.println("AUTH RESULT: FAILED - Bearer token missing");

   response.sendError(
           HttpServletResponse.SC_UNAUTHORIZED,
           "Bearer token required"
   );

   return false;
  }

  // Verify token
  String token = authorization.substring(7);
  TokenService.Principal principal = tokens.verify(token);

  if (principal == null) {

   System.out.println("AUTH RESULT: FAILED - Invalid or expired token");

   response.sendError(
           HttpServletResponse.SC_UNAUTHORIZED,
           "Invalid or expired token"
   );

   return false;
  }

  System.out.println("TOKEN ROLE: " + principal.role());
  System.out.println("PRINCIPAL ID: " + principal.id());

  // Check administrator permissions
  boolean adminRequest =
          request.getRequestURI().startsWith("/api/admin/") ||
                  (
                          request.getRequestURI().startsWith("/api/atms/") &&
                                  !request.getMethod().equalsIgnoreCase("GET")
                  );

  if (adminRequest && !"ADMIN".equals(principal.role())) {

   System.out.println("AUTH RESULT: FAILED - Admin role required");

   response.sendError(
           HttpServletResponse.SC_FORBIDDEN,
           "Administrator role required"
   );

   return false;
  }

  // Store authenticated principal
  request.setAttribute("principal", principal);

  System.out.println("AUTH RESULT: SUCCESS");
  System.out.println("============================================\n");

  return true;
 }
}
