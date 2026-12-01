package dev.caiovitor.streamingmusic.controller;

import dev.caiovitor.streamingmusic.dto.ArtistProfileResponseDTO;
import dev.caiovitor.streamingmusic.dto.ArtistResponseDTO;
import dev.caiovitor.streamingmusic.dto.CreateArtistDTO;
import dev.caiovitor.streamingmusic.security.CustomUserDetails;
import dev.caiovitor.streamingmusic.service.ArtistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RequestMapping("/artists")
@RequiredArgsConstructor
@RestController
public class ArtistController {

    private final ArtistService artistService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> createArtist(
            @Valid CreateArtistDTO createArtist,
            @AuthenticationPrincipal CustomUserDetails userDetails){

        UUID artistId = artistService.createArtist(createArtist,userDetails);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(artistId)
                .toUri();

        return ResponseEntity.created(location).build();

    }

    @GetMapping("/{id}")
    public ResponseEntity<ArtistProfileResponseDTO> getArtistById(@PathVariable UUID id){

        ArtistProfileResponseDTO artistProfileResponse = artistService.toProfileResponse(id);
        return ResponseEntity.ok(artistProfileResponse);
    }

    @PreAuthorize("hasRole('ARTIST')")
    @GetMapping("/me")
    public ResponseEntity<ArtistProfileResponseDTO>  getArtistProfile(@AuthenticationPrincipal CustomUserDetails userDetails){

        ArtistProfileResponseDTO ArtistProfileResponse = artistService.toProfileResponse(userDetails);
        return ResponseEntity.ok(ArtistProfileResponse);

    }
}
