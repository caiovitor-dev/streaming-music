package dev.caiovitor.streamingmusic.mapper;

import dev.caiovitor.streamingmusic.dto.ArtistProfileResponseDTO;
import dev.caiovitor.streamingmusic.dto.ArtistResponseDTO;
import dev.caiovitor.streamingmusic.dto.CreateArtistDTO;
import dev.caiovitor.streamingmusic.dto.UpdateArtistDTO;
import dev.caiovitor.streamingmusic.entity.Artist;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ArtistMapper {


    @Mapping(target = "profileImageKey",ignore = true)
    @Mapping(target = "bannerImageKey",ignore = true)
    Artist toEntity(CreateArtistDTO createArtist);

    @Mapping(target = "profileImageUrl",source = "profileImageKey")
    ArtistResponseDTO toDTO(Artist artist);

    @Mapping(target = "profileImageUrl",ignore = true)
    @Mapping(target = "profileBannerUrl",ignore = true)
    ArtistProfileResponseDTO toArtistProfileResponse(Artist artist);


    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "profileImageKey",ignore = true)
    @Mapping(target = "bannerImageKey",ignore = true)
    void updateArtist(UpdateArtistDTO updateArtist, @MappingTarget Artist artist);

//
}
