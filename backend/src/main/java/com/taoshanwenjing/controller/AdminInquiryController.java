package com.taoshanwenjing.controller;

import com.taoshanwenjing.common.ApiResponse;
import com.taoshanwenjing.dto.InquiryFollowRequest;
import com.taoshanwenjing.entity.Inquiry;
import com.taoshanwenjing.service.InquiryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/inquiries")
@RequiredArgsConstructor
public class AdminInquiryController {

    private final InquiryService inquiryService;

    @GetMapping
    public ApiResponse<List<Inquiry>> list(
            @RequestParam(required = false) String channel,
            @RequestParam(required = false) String followStatus) {
        return ApiResponse.ok(inquiryService.listInquiries(channel, followStatus));
    }

    @PatchMapping("/{id}/follow")
    public ApiResponse<Inquiry> updateFollow(@PathVariable Long id,
                                             @Valid @RequestBody InquiryFollowRequest request) {
        return ApiResponse.ok("跟进状态已更新", inquiryService.updateFollowStatus(id, request));
    }
}
