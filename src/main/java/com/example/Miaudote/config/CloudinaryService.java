
package com.example.Miaudote.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    public Map uploadImage(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "A imagem não pode estar vazia."
            );
        }

        if (file.getContentType() == null ||
                !file.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException(
                    "O arquivo precisa ser uma imagem."
            );
        }

        // Limite de 5 MB
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "A imagem deve ter no máximo 5 MB."
            );
        }

        try {
            return cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "miaudote/animals",
                            "resource_type", "image"
                    )
            );

        } catch (IOException e) {
            throw new RuntimeException(
                    "Erro ao enviar imagem para o Cloudinary", e
            );
        }
    }

    public void deleteImage(String publicId) {

        try {
            Map result = cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.emptyMap()
            );

            if (!"ok".equals(result.get("result"))) {
                throw new RuntimeException(
                        "Não foi possível excluir a imagem do Cloudinary."
                );
            }

        } catch (IOException e) {
            throw new RuntimeException(
                    "Erro ao excluir imagem do Cloudinary", e
            );
        }
    }
}
