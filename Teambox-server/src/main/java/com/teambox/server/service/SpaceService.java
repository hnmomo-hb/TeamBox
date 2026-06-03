package com.teambox.server.service;

import com.teambox.server.dto.*;

import java.util.List;

public interface SpaceService {

    SpaceResponse create(Long userId, SpaceCreateRequest request);

    List<SpaceResponse> listMySpaces(Long userId);

    SpaceResponse getById(Long spaceId);

    SpaceResponse update(Long spaceId, SpaceUpdateRequest request);

    void delete(Long spaceId);

    void addMember(Long spaceId, Long operatorUserId, MemberAddRequest request);

    void removeMember(Long spaceId, Long memberId);

    List<MemberResponse> listMembers(Long spaceId);

    void updateMemberRole(Long spaceId, Long memberId, Integer role);
    List<SpaceResponse> listPublicSpaces(Long userId);
    void joinPublicSpace(Long spaceId, Long userId);
}
