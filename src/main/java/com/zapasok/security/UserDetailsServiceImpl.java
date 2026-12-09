package com.zapasok.security;

import java.util.Locale;

import com.zapasok.domain.AppUser;
import com.zapasok.repository.AppUserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserDetailsServiceImpl implements UserDetailsService {

	private final AppUserRepository appUserRepository;

	public UserDetailsServiceImpl(AppUserRepository appUserRepository) {
		this.appUserRepository = appUserRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String rawUsername) throws UsernameNotFoundException {
		String key = canonicalUsername(rawUsername);
		AppUser user = appUserRepository.findByCanonicalUsername(key)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
		return new AppUserPrincipal(
				user.getId(),
				user.getUsername(),
				user.getDisplayName(),
				user.getEmail(),
				user.getPasswordHash(),
				user.getRole()
		);
	}

	public static String canonicalUsername(String rawUsername) {
		if (rawUsername == null) {
			return "";
		}
		return rawUsername.strip().toLowerCase(Locale.ROOT);
	}

}
