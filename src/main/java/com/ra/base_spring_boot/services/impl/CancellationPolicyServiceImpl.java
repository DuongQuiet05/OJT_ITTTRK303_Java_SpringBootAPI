package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.policy.CreateCancellationPolicyRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.policy.CancellationPolicyDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.CancellationPolicy;
import com.ra.base_spring_boot.model.entity.PolicyAssignment;
import com.ra.base_spring_boot.model.enums.CancellationPolicyStatus;
import com.ra.base_spring_boot.model.enums.PolicyScope;
import com.ra.base_spring_boot.repository.policy.CancellationPolicyRepo;
import com.ra.base_spring_boot.services.CancellationPolicyService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@RequiredArgsConstructor
@Service
public class CancellationPolicyServiceImpl implements CancellationPolicyService {
    private final CancellationPolicyRepo policyRepo;

    @Transactional
    public ApiResponse<CancellationPolicyDTO> createPolicy(CreateCancellationPolicyRequest req) {
        String name = req.getName().trim();

        validatePolicy(req);

        CancellationPolicy p = new CancellationPolicy();
        p.setName(name);
        p.setDescriptions(req.getDescriptions());
        p.setCancelTimeLimitMinutes(req.getCancelTimeLimitMinutes());
        p.setRefundPercentage(req.getRefundPercentage());
        p.setStatus( CancellationPolicyStatus.ENABLED);
        p.setValidFrom(req.getValidFrom());
        p.setValidTo(req.getValidTo());

        try {
            var saved = policyRepo.saveAndFlush(p);
            return ApiResponse.success(mapToDTO(saved), "Policy created successfully");
        } catch (DataIntegrityViolationException e) {
            throw new HttpBadRequest("Policy name already exists");
        }
    }

    @Override
    public ApiResponse<Void> deletePolicy(Integer id) {
        CancellationPolicy c = policyRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Cancellation Policy not found"));
        c.setStatus(CancellationPolicyStatus.DISABLED);
        policyRepo.save(c);
        return ApiResponse.success(null, "Policy deleted successfully");
    }


//    @Transactional
//    public ApiResponse<Void> assignPolicy(Integer policyId, PolicyScope scope, Integer targetId) {
//        CancellationPolicy policy = policyRepo.findById(policyId)
//                .orElseThrow(() -> new NoSuchElementException("Policy not found"));
//        if (policy.getStatus() != CancellationPolicyStatus.ENABLED) {
//            throw new HttpBadRequest("Only ENABLED policies can be assigned");
//        }
//
//        // tắt các assignment active cùng scope/target
//        assignmentRepo.deactivateByScopeAndTarget(scope, targetId);
//
//        PolicyAssignment a = new PolicyAssignment();
//        a.setPolicy(policy);
//        a.setScope(scope);
//        a.setTargetId(scope == PolicyScope.GLOBAL ? null : targetId);
//        a.setActive(true);
//
//        assignmentRepo.save(a);
//        return ApiResponse.success(null, "Policy assigned");
//    }


    //helper -------------------------------------------------

    private CancellationPolicyDTO mapToDTO(CancellationPolicy p) {
        return CancellationPolicyDTO.builder()
                .id(p.getId())
                .name(p.getName())
                .descriptions(p.getDescriptions())
                .cancelTimeLimitMinutes(p.getCancelTimeLimitMinutes())
                .refundPercentage(p.getRefundPercentage())
                .status(p.getStatus())
                .validFrom(p.getValidFrom())
                .validTo(p.getValidTo())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }

    private void validatePolicy (CreateCancellationPolicyRequest req){
        String name = req.getName().trim();
        if (policyRepo.existsByName(name)) {
            throw new HttpBadRequest("Policy name already exists");
        }
        if (req.getRefundPercentage() < 0 || req.getRefundPercentage() > 100) {
            throw new HttpBadRequest("Refund percentage must be 0..100");
        }
        if (req.getCancelTimeLimitMinutes() == null || req.getCancelTimeLimitMinutes() <= 0) {
            throw new HttpBadRequest("Cancellation time limit must be > 0 minutes");
        }
        if (req.getValidTo() != null && req.getValidFrom() != null
                && req.getValidTo().isBefore(req.getValidFrom())) {
            throw new HttpBadRequest("validTo must be after validFrom");
        }


    }

}
