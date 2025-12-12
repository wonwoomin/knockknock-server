package AISL.KNOCK_KNOCK.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponse {

    @Getter
    @AllArgsConstructor
    public static class UserDto {
        private Long id;
        private String name;
        private String email;
    }

    private UserDto user;
}

