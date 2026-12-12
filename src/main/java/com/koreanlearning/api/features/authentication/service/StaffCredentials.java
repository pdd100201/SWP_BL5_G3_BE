package com.koreanlearning.api.features.authentication.service;
import java.util.List;
import org.springframework.security.core.userdetails.*;
public class StaffCredentials implements UserDetailsService {
 private final List<UserDetails> users;
 public StaffCredentials(List<UserDetails> users){this.users=List.copyOf(users);}
 @Override public UserDetails loadUserByUsername(String username){return users.stream().filter(u->u.getUsername().equalsIgnoreCase(username)).findFirst().orElseThrow(()->new UsernameNotFoundException(username));}
}
