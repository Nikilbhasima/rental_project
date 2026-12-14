package com.my_housing.rental_backend.core.user.dto;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserRequestDto {

    private String phone;

    private String email;

    private String username;

    private MultipartFile image;

}
