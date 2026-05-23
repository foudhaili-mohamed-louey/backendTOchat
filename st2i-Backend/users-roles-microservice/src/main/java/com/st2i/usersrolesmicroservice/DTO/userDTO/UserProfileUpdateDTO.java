package com.st2i.usersrolesmicroservice.DTO.userDTO;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileUpdateDTO {

    @NotBlank
    @Size(max = 255)
    private String firstName;

    @NotBlank
    @Size(max = 255)
    private String lastName;

    @NotBlank
    @Email
    @Size(max = 255)
    private String email;

    @NotBlank
    @Pattern(regexp = "^[0-9]{8}$", message = "Phone must be 8 digits")
    private String phone;

    private String photoUrl;

    @NotBlank
    @Pattern(regexp = "^(Male|Female)$", message = "Sex must be Male or Female")
    private String sex;

    @NotBlank
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Date must be YYYY-MM-DD")
    private String hireDate;

    @NotBlank
    @Size(min = 2, max = 30)
    private String profession;

    // isActive NOT here — user cannot activate/deactivate themselves
    // roleMetadataId NOT here — user cannot change their own role
    // password NOT here — handled separately via UserPasswordChangeDTO
}