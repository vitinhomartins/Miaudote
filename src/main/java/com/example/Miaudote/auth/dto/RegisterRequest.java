
package com.example.Miaudote.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 2, max = 120)
        String name,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Size(max = 180)
        String email,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 8, max = 72)
        String password

) {}
