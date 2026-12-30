package com.taoshanwenjing.controller;

import com.taoshanwenjing.common.ApiResponse;
import com.taoshanwenjing.dto.ClayDetailVO;
import com.taoshanwenjing.dto.ClaySaveRequest;
import com.taoshanwenjing.service.ClayService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/clays")
@RequiredArgsConstructor
public class AdminClayController {

    private final ClayService clayService;

    @GetMapping
    public ApiResponse<List<ClayDetailVO>> listAll() {
        return ApiResponse.ok(clayService.listClays(false));
    }

    @GetMapping("/{id}")
    public ApiResponse<ClayDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.ok(clayService.getClayById(id));
    }

    @PostMapping
    public ApiResponse<ClayDetailVO> create(@Valid @RequestBody ClaySaveRequest request) {
        return ApiResponse.ok("泥料新增成功", clayService.createClay(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<ClayDetailVO> update(@PathVariable Long id, @Valid @RequestBody ClaySaveRequest request) {
        return ApiResponse.ok("泥料更新成功", clayService.updateClay(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        clayService.deleteClay(id);
        return ApiResponse.ok("已删除", null);
    }
}
