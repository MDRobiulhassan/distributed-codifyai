package com.codifyai.distributed.account_service.mapper;

import com.codifyai.distributed.account_service.dto.request.auth.SignupRequest;
import com.codifyai.distributed.account_service.dto.response.auth.UserProfileResponse;
import com.codifyai.distributed.account_service.entity.User;
import com.codifyai.distributed.common_lib.dto.UserDto;
import com.codifyai.distributed.common_lib.security.JwtUserPrinciple;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toEntity(SignupRequest signupRequest);

    @Mapping(source = "userId", target = "id")
    UserProfileResponse toUserProfileResponse(JwtUserPrinciple user);

    UserDto toUserDto(User user);
}
