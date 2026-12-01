package dev.caiovitor.streamingmusic.dto;

import java.util.UUID;

public record ArtistProfileResponseDTO(
        UUID id,
        String name,
        String bio,
        String profileImageUrl,
        String profileBannerUrl
) {

    public ArtistProfileResponseDTO withProfileImageUrlAndBannerUrl(String profileImageUrl, String profileBannerUrl){

        return new ArtistProfileResponseDTO(
                id,
                name,
                bio,
                profileImageUrl,
                profileBannerUrl

        );
    }
}
