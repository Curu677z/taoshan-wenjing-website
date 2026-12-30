package com.taoshanwenjing.controller;

import com.taoshanwenjing.common.ApiResponse;
import com.taoshanwenjing.dto.ClayDetailVO;
import com.taoshanwenjing.dto.InquiryCreateRequest;
import com.taoshanwenjing.dto.VesselVO;
import com.taoshanwenjing.entity.Inquiry;
import com.taoshanwenjing.service.ClayService;
import com.taoshanwenjing.service.InquiryService;
import com.taoshanwenjing.service.SiteConfigService;
import com.taoshanwenjing.service.VesselService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicApiController {

    private final ClayService clayService;
    private final VesselService vesselService;
    private final InquiryService inquiryService;
    private final SiteConfigService siteConfigService;

    @GetMapping("/clays")
    public ApiResponse<List<ClayDetailVO>> listClays() {
        return ApiResponse.ok(clayService.listClays(true));
    }

    @GetMapping("/vessels")
    public ApiResponse<List<VesselVO>> listVessels(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String clayKey) {
        return ApiResponse.ok(vesselService.listVessels(category, clayKey, true));
    }

    @GetMapping("/site-config")
    public ApiResponse<Map<String, String>> siteConfig() {
        return ApiResponse.ok(siteConfigService.getAllAsMap());
    }

    @PostMapping("/inquiries")
    public ApiResponse<Inquiry> createInquiry(@Valid @RequestBody InquiryCreateRequest request,
                                              HttpServletRequest httpRequest) {
        String ip = resolveClientIp(httpRequest);
        return ApiResponse.ok("提交成功", inquiryService.submitInquiry(request, ip));
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwarded)) {
            return forwarded.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        return StringUtils.hasText(realIp) ? realIp.trim() : request.getRemoteAddr();
    }
}
