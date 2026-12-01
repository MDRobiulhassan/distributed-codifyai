package com.codifyai.distributed.workspace_service.service;

import com.codifyai.distributed.workspace_service.dto.request.member.InviteMemberRequest;
import com.codifyai.distributed.workspace_service.dto.request.member.UpdateMemberRoleRequest;
import com.codifyai.distributed.workspace_service.dto.response.member.MemberResponse;

import java.util.List;

public interface ProjectMemberService {
    List<MemberResponse> getProjectMembers(Long projectId);

    MemberResponse inviteMember(Long projectId, InviteMemberRequest request);

    MemberResponse updateMemberRole(Long projectId, Long memberId, UpdateMemberRoleRequest request);

    void deleteProjectMember(Long projectId, Long memberId);
}
