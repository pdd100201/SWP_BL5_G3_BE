package com.koreanlearning.api.modules.auth.service;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
@Service @Primary
public class DatabaseUserDetails implements UserDetailsService{
 private final JdbcTemplate jdbc;
 public DatabaseUserDetails(JdbcTemplate jdbc){this.jdbc=jdbc;}
 @Override public UserDetails loadUserByUsername(String email){
  return jdbc.query("SELECT email,password_hash,role,status FROM users WHERE email=?",(r,n)->User.withUsername(r.getString("email"))
   .password(r.getString("password_hash")).roles("EXPERT".equals(r.getString("role")) ? "LEARNER" : r.getString("role")).disabled(!"ACTIVE".equals(r.getString("status"))).build(),email)
   .stream().findFirst().orElseThrow(()->new UsernameNotFoundException("Invalid credentials"));
 }
}
