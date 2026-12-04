package dev.caiovitor.streamingmusic.service;

import dev.caiovitor.streamingmusic.dto.ArtistProfileResponseDTO;
import dev.caiovitor.streamingmusic.dto.ArtistResponseDTO;
import dev.caiovitor.streamingmusic.dto.CreateArtistDTO;
import dev.caiovitor.streamingmusic.dto.UpdateArtistDTO;
import dev.caiovitor.streamingmusic.entity.Artist;
import dev.caiovitor.streamingmusic.entity.Role;
import dev.caiovitor.streamingmusic.entity.User;
import dev.caiovitor.streamingmusic.exception.*;
import dev.caiovitor.streamingmusic.mapper.ArtistMapper;
import dev.caiovitor.streamingmusic.repository.ArtistRepository;
import dev.caiovitor.streamingmusic.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ArtistService {

    private final ArtistRepository artistRepository;
    private final ArtistMapper artistMapper;
    private final S3Service s3Service;
    private final RoleService roleService;
    private final UserService userService;



    @Transactional
    public UUID createArtist(CreateArtistDTO createArtist, CustomUserDetails userDetails) {
        if(artistRepository.existsByUserId(userDetails.getUser().getId())){
            throw new ArtistAlreadyExistsException("Artist already exists for this user");
        }

        Artist artist = artistMapper.toEntity(createArtist);

        User user = userService.findById(userDetails.getUser().getId());

        Role role = roleService.findByName("ROLE_ARTIST")
                .orElseThrow(() -> new RoleNotFoundException("Role Not Found.")) ;

        user.getRoles().add(role);
        artist.setUser(user);

        if (createArtist.profileImage() != null) {
            validateImage(createArtist.profileImage());
            artist.setProfileImageKey(s3Service.uploadFile(createArtist.profileImage(),"images"));
        }

        if (createArtist.bannerImage() != null) {
            validateImage(createArtist.bannerImage());
           artist.setBannerImageKey(s3Service.uploadFile(createArtist.bannerImage(), "images"));
        }


        artistRepository.save(artist);
        return artist.getId();
    }

    public Artist findById(UUID id){
        return artistRepository.findById(id)
                .orElseThrow(() -> new ArtistNotFoundException("Artist not found"));
    }

    public ArtistProfileResponseDTO toProfileResponse(UUID id){
      return toProfileResponse(findById(id));
    }

    public ArtistProfileResponseDTO toProfileResponse(CustomUserDetails userDetails){
        return toProfileResponse(findArtistByUserId(userDetails.getUser().getId()));
    }


    public ArtistProfileResponseDTO toProfileResponse(Artist artist){

        ArtistProfileResponseDTO artistProfileResponse = artistMapper.toArtistProfileResponse(artist);

        return artistProfileResponse.withProfileImageUrlAndBannerUrl(
                resolveFileUrl(artistProfileResponse.profileImageUrl()),
                resolveFileUrl(artistProfileResponse.profileBannerUrl())
        );
    }

    public Artist findArtistByUserId(UUID id) {
       return artistRepository.findByUserId(id)
                .orElseThrow(() -> new ArtistNotFoundException("Artist not found"));

    }
    public ArtistResponseDTO toResponse(Artist artist){

        ArtistResponseDTO dto = artistMapper.toDTO(artist);
        return dto.withProfileImageUrl(resolveFileUrl(dto.profileImageUrl()));
    }


    @Transactional
    public void updateArtist(UpdateArtistDTO updateArtist,CustomUserDetails customUserDetails){

        Artist artist = artistRepository.findByUserId(customUserDetails.getUser().getId())
                        .orElseThrow(() -> new ArtistNotFoundException("Artist not found"));

        artistMapper.updateArtist(updateArtist,artist);

        artistRepository.save(artist);

    }

    private String resolveFileUrl(String fileKey){
        return fileKey == null ? null : s3Service.presignedUrl(fileKey).toString();
    }

    private void validateImage(MultipartFile image){

        long maxImageByte = DataSize.ofMegabytes(5).toBytes();

        if(!"image/jpeg".equals(image.getContentType()) && !"image/png".equals(image.getContentType())){
            throw new InvalidFileException("Only JPEG and PNG images are allowed.");
        }

        if(image.isEmpty()){
            throw  new FileEmptyException("The file is empty");
        }

        if (image.getSize() > maxImageByte){
            throw  new FileSizeExceededException("The image exceeded the 5 MB size limit.");
        }

    }
}
