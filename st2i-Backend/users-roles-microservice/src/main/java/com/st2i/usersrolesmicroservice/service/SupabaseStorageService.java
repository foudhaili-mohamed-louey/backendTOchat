package com.st2i.usersrolesmicroservice.service;

import com.st2i.usersrolesmicroservice.Config.SupabaseProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupabaseStorageService {

    private final SupabaseProperties supabaseProperties;
    private final WebClient.Builder  webClientBuilder;

    /**
     * Uploads a file to Supabase Storage bucket "avatars"
     * and returns the public URL.
     *
     * @param file the image file from the multipart request
     * @return public URL string of the uploaded image
     */
    public String uploadAvatar(MultipartFile file) {
        // generate a unique filename to avoid collisions
        String extension = getExtension(file.getOriginalFilename());
        String filename  = "avatars/" + UUID.randomUUID() + extension;

        byte[] fileBytes;
        try {
            fileBytes = file.getBytes();
        } catch (Exception e) {
            throw new RuntimeException("Failed to read uploaded file", e);
        }

        String uploadUrl = supabaseProperties.getUrl()
                + "/storage/v1/object/"
                + supabaseProperties.getBucket()
                + "/" + filename;

        // upload to Supabase using PUT
        webClientBuilder.build()
                .put()
                .uri(uploadUrl)
                .header("Authorization", "Bearer " + supabaseProperties.getServiceRoleKey())
                .header("x-upsert", "true")   // overwrite if same name exists
                .contentType(MediaType.parseMediaType(
                        file.getContentType() != null ? file.getContentType() : "image/jpeg"))
                .body(BodyInserters.fromValue(fileBytes))
                .retrieve()
                .onStatus(HttpStatusCode::isError, response ->
                        response.bodyToMono(String.class).map(body -> {
                            log.error("Supabase upload error: {}", body);
                            return new RuntimeException("Supabase upload failed: " + body);
                        })
                )
                .bodyToMono(String.class)
                .block(); // blocking is fine — our backend is not reactive

        // build and return the public URL
        String publicUrl = supabaseProperties.getUrl()
                + "/storage/v1/object/public/"
                + supabaseProperties.getBucket()
                + "/" + filename;

        log.info("Avatar uploaded successfully: {}", publicUrl);
        return publicUrl;
    }

    // ===== HELPER =====
    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return ".jpg";
        return filename.substring(filename.lastIndexOf("."));
    }
}