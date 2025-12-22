package AISL.KNOCK_KNOCK.security;

import AISL.KNOCK_KNOCK.entity.User;
import AISL.KNOCK_KNOCK.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("등록되지 않은 이메일입니다.")
                );

        return new CustomUserDetails(user);
    }
}

