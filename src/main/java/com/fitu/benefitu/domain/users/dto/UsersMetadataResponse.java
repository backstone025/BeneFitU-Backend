package com.fitu.benefitu.domain.users.dto;

import java.util.List;

public record UsersMetadataResponse(
        List<UsersSchoolDto> schools,
        List<String> residences
) {
}
