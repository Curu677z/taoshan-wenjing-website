package com.taoshanwenjing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taoshanwenjing.common.BusinessException;
import com.taoshanwenjing.dto.VesselSaveRequest;
import com.taoshanwenjing.dto.VesselVO;
import com.taoshanwenjing.entity.Clay;
import com.taoshanwenjing.entity.Vessel;
import com.taoshanwenjing.mapper.ClayMapper;
import com.taoshanwenjing.mapper.VesselMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VesselService {

    private static final Map<String, String> CATEGORY_LABELS = Map.of(
            "teapot", "经典紫砂壶",
            "teapet", "紫砂文创 & 茶宠",
            "giftset", "茶席 & 商务礼盒"
    );

    private final VesselMapper vesselMapper;
    private final ClayMapper clayMapper;

    public List<VesselVO> listVessels(String category, String clayKey, boolean onlyPublished) {
        Long filterClayId = null;
        if (StringUtils.hasText(clayKey) && !"all".equalsIgnoreCase(clayKey)) {
            Clay clay = clayMapper.selectOne(new LambdaQueryWrapper<Clay>().eq(Clay::getClayKey, clayKey));
            if (clay == null) {
                return Collections.emptyList();
            }
            filterClayId = clay.getId();
        }

        LambdaQueryWrapper<Vessel> wrapper = new LambdaQueryWrapper<Vessel>()
                .eq(StringUtils.hasText(category) && !"all".equalsIgnoreCase(category), Vessel::getCategory, category)
                .eq(filterClayId != null, Vessel::getClayId, filterClayId)
                .in(onlyPublished, Vessel::getStatus, List.of(1, 2))
                .orderByAsc(Vessel::getSortOrder)
                .orderByDesc(Vessel::getId);

        List<Vessel> vessels = vesselMapper.selectList(wrapper);
        if (vessels.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> clayIds = vessels.stream()
                .map(Vessel::getClayId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, Clay> clayMap = clayIds.isEmpty()
                ? Collections.emptyMap()
                : clayMapper.selectByIds(clayIds).stream()
                .collect(Collectors.toMap(Clay::getId, Function.identity()));

        return vessels.stream()
                .map(v -> toVO(v, clayMap.get(v.getClayId())))
                .toList();
    }

    public VesselVO getVesselById(Long id) {
        Vessel vessel = vesselMapper.selectById(id);
        if (vessel == null) {
            throw new BusinessException(404, "未找到对应器物");
        }
        Clay clay = vessel.getClayId() == null ? null : clayMapper.selectById(vessel.getClayId());
        return toVO(vessel, clay);
    }

    public VesselVO createVessel(VesselSaveRequest req) {
        validateCategory(req.getCategory());
        Vessel vessel = new Vessel();
        applyFields(vessel, req);
        vesselMapper.insert(vessel);
        return getVesselById(vessel.getId());
    }

    public VesselVO updateVessel(Long id, VesselSaveRequest req) {
        validateCategory(req.getCategory());
        Vessel vessel = vesselMapper.selectById(id);
        if (vessel == null) {
            throw new BusinessException(404, "未找到要修改的器物");
        }
        applyFields(vessel, req);
        vesselMapper.updateById(vessel);
        return getVesselById(id);
    }

    public void deleteVessel(Long id) {
        vesselMapper.deleteById(id);
    }

    private void validateCategory(String category) {
        if (!CATEGORY_LABELS.containsKey(category)) {
            throw new BusinessException("分类仅支持 teapot / teapet / giftset");
        }
    }

    private void applyFields(Vessel vessel, VesselSaveRequest req) {
        vessel.setSkuCode(StringUtils.hasText(req.getSkuCode()) ? req.getSkuCode().trim() : null);
        vessel.setName(req.getName().trim());
        vessel.setCategory(req.getCategory().trim());
        vessel.setShapeType(req.getShapeType());
        vessel.setClayId(req.getClayId());
        vessel.setCapacity(req.getCapacity());
        vessel.setCraftDesc(req.getCraftDesc());
        vessel.setAuthorName(req.getAuthorName());
        vessel.setTeaPairing(req.getTeaPairing());
        vessel.setSummary(req.getSummary());
        vessel.setDetails(req.getDetails());
        vessel.setCoverImage(req.getCoverImage().trim());
        vessel.setPourVideoUrl(req.getPourVideoUrl());
        vessel.setPriceText(StringUtils.hasText(req.getPriceText()) ? req.getPriceText().trim() : "详询客服");
        vessel.setCustomizable(req.getCustomizable() == null ? 1 : req.getCustomizable());
        vessel.setIsFeatured(req.getIsFeatured() == null ? 0 : req.getIsFeatured());
        vessel.setSortOrder(req.getSortOrder() == null ? 0 : req.getSortOrder());
        vessel.setStatus(req.getStatus() == null ? 1 : req.getStatus());
    }

    private VesselVO toVO(Vessel v, Clay clay) {
        VesselVO vo = new VesselVO();
        vo.setId(v.getId());
        vo.setSkuCode(v.getSkuCode());
        vo.setName(v.getName());
        vo.setCategory(v.getCategory());
        vo.setCategoryLabel(CATEGORY_LABELS.getOrDefault(v.getCategory(), v.getCategory()));
        vo.setShapeType(v.getShapeType());
        vo.setClayId(v.getClayId());
        if (clay != null) {
            vo.setClayKey(clay.getClayKey());
            vo.setClayName(clay.getName());
            vo.setClaySwatchColor(clay.getSwatchColor());
        }
        vo.setCapacity(v.getCapacity());
        vo.setCraftDesc(v.getCraftDesc());
        vo.setAuthorName(v.getAuthorName());
        vo.setTeaPairing(v.getTeaPairing());
        vo.setSummary(v.getSummary());
        vo.setDetails(v.getDetails());
        vo.setCoverImage(v.getCoverImage());
        vo.setPourVideoUrl(v.getPourVideoUrl());
        vo.setPriceText(v.getPriceText());
        vo.setCustomizable(v.getCustomizable());
        vo.setIsFeatured(v.getIsFeatured());
        vo.setSortOrder(v.getSortOrder());
        vo.setStatus(v.getStatus());
        return vo;
    }
}
