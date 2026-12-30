package com.taoshanwenjing.controller;

import com.taoshanwenjing.common.ApiResponse;
import com.taoshanwenjing.dto.VesselSaveRequest;
import com.taoshanwenjing.dto.VesselVO;
import com.taoshanwenjing.service.VesselService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/vessels")
@RequiredArgsConstructor
public class AdminVesselController {

    private final VesselService vesselService;

    @GetMapping
    public ApiResponse<List<VesselVO>> listAll(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String clayKey) {
        return ApiResponse.ok(vesselService.listVessels(category, clayKey, false));
    }

    @GetMapping("/{id}")
    public ApiResponse<VesselVO> detail(@PathVariable Long id) {
        return ApiResponse.ok(vesselService.getVesselById(id));
    }

    @PostMapping
    public ApiResponse<VesselVO> create(@Valid @RequestBody VesselSaveRequest request) {
        return ApiResponse.ok("器物上架成功", vesselService.createVessel(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<VesselVO> update(@PathVariable Long id, @Valid @RequestBody VesselSaveRequest request) {
        return ApiResponse.ok("器物更新成功", vesselService.updateVessel(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        vesselService.deleteVessel(id);
        return ApiResponse.ok("已删除", null);
    }
}
