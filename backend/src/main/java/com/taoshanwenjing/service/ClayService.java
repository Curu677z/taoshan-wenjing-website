package com.taoshanwenjing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taoshanwenjing.common.BusinessException;
import com.taoshanwenjing.dto.ClayDetailVO;
import com.taoshanwenjing.dto.ClaySaveRequest;
import com.taoshanwenjing.entity.Clay;
import com.taoshanwenjing.entity.ClayTemp;
import com.taoshanwenjing.mapper.ClayMapper;
import com.taoshanwenjing.mapper.ClayTempMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClayService {

    private final ClayMapper clayMapper;
    private final ClayTempMapper clayTempMapper;

    public List<ClayDetailVO> listClays(boolean onlyPublished) {
        LambdaQueryWrapper<Clay> wrapper = new LambdaQueryWrapper<Clay>()
                .eq(onlyPublished, Clay::getStatus, 1)
                .orderByAsc(Clay::getSortOrder)
                .orderByAsc(Clay::getId);
        List<Clay> clays = clayMapper.selectList(wrapper);
        if (clays.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> clayIds = clays.stream().map(Clay::getId).toList();
        List<ClayTemp> allTemps = clayTempMapper.selectList(
                new LambdaQueryWrapper<ClayTemp>()
                        .in(ClayTemp::getClayId, clayIds)
                        .orderByAsc(ClayTemp::getSortOrder)
                        .orderByAsc(ClayTemp::getId)
        );
        Map<Long, List<ClayTemp>> tempMap = allTemps.stream()
                .collect(Collectors.groupingBy(ClayTemp::getClayId));

        return clays.stream()
                .map(clay -> toVO(clay, tempMap.getOrDefault(clay.getId(), Collections.emptyList())))
                .toList();
    }

    public ClayDetailVO getClayById(Long id) {
        Clay clay = clayMapper.selectById(id);
        if (clay == null) {
            throw new BusinessException(404, "未找到对应泥料档案");
        }
        List<ClayTemp> temps = clayTempMapper.selectList(
                new LambdaQueryWrapper<ClayTemp>()
                        .eq(ClayTemp::getClayId, id)
                        .orderByAsc(ClayTemp::getSortOrder)
        );
        return toVO(clay, temps);
    }

    @Transactional(rollbackFor = Exception.class)
    public ClayDetailVO createClay(ClaySaveRequest req) {
        Clay clay = new Clay();
        applyFields(clay, req);
        clayMapper.insert(clay);
        replaceClayTemps(clay.getId(), req.getTemps());
        return getClayById(clay.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public ClayDetailVO updateClay(Long id, ClaySaveRequest req) {
        Clay clay = clayMapper.selectById(id);
        if (clay == null) {
            throw new BusinessException(404, "未找到要修改的泥料");
        }
        applyFields(clay, req);
        clayMapper.updateById(clay);
        if (req.getTemps() != null) {
            replaceClayTemps(id, req.getTemps());
        }
        return getClayById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteClay(Long id) {
        clayMapper.deleteById(id);
    }

    private void applyFields(Clay clay, ClaySaveRequest req) {
        clay.setClayKey(req.getClayKey().trim());
        clay.setCode(req.getCode().trim());
        clay.setName(req.getName().trim());
        clay.setSeries(req.getSeries().trim());
        clay.setTagline(req.getTagline());
        clay.setOriginNote(req.getOriginNote());
        clay.setMeshSpec(req.getMeshSpec());
        clay.setAgingPeriod(req.getAgingPeriod());
        clay.setShrinkageRate(req.getShrinkageRate());
        clay.setTeaPairing(req.getTeaPairing());
        clay.setSwatchColor(StringUtils.hasText(req.getSwatchColor()) ? req.getSwatchColor().trim() : "#6B4C43");
        clay.setCoverImage(req.getCoverImage());
        clay.setSampleAvailable(req.getSampleAvailable() == null ? 1 : req.getSampleAvailable());
        clay.setMinOrderNote(req.getMinOrderNote());
        clay.setSortOrder(req.getSortOrder() == null ? 0 : req.getSortOrder());
        clay.setStatus(req.getStatus() == null ? 1 : req.getStatus());
    }

    private void replaceClayTemps(Long clayId, List<ClaySaveRequest.ClayTempItem> items) {
        clayTempMapper.delete(new LambdaQueryWrapper<ClayTemp>().eq(ClayTemp::getClayId, clayId));
        if (CollectionUtils.isEmpty(items)) {
            return;
        }
        int idx = 1;
        for (ClaySaveRequest.ClayTempItem item : items) {
            ClayTemp temp = new ClayTemp();
            temp.setClayId(clayId);
            temp.setTempLabel(item.getTempLabel().trim());
            temp.setSwatchColor(item.getSwatchColor().trim());
            temp.setTileImage(item.getTileImage());
            temp.setFiringDesc(item.getFiringDesc().trim());
            temp.setSortOrder(item.getSortOrder() == null ? idx : item.getSortOrder());
            clayTempMapper.insert(temp);
            idx++;
        }
    }

    private ClayDetailVO toVO(Clay clay, List<ClayTemp> temps) {
        ClayDetailVO vo = new ClayDetailVO();
        vo.setId(clay.getId());
        vo.setClayKey(clay.getClayKey());
        vo.setCode(clay.getCode());
        vo.setName(clay.getName());
        vo.setSeries(clay.getSeries());
        vo.setTagline(clay.getTagline());
        vo.setOriginNote(clay.getOriginNote());
        vo.setMeshSpec(clay.getMeshSpec());
        vo.setAgingPeriod(clay.getAgingPeriod());
        vo.setShrinkageRate(clay.getShrinkageRate());
        vo.setTeaPairing(clay.getTeaPairing());
        vo.setSwatchColor(clay.getSwatchColor());
        vo.setCoverImage(clay.getCoverImage());
        vo.setSampleAvailable(clay.getSampleAvailable());
        vo.setMinOrderNote(clay.getMinOrderNote());
        vo.setSortOrder(clay.getSortOrder());
        vo.setStatus(clay.getStatus());
        vo.setTemps(temps.stream().map(t -> {
            ClayDetailVO.ClayTempVO tv = new ClayDetailVO.ClayTempVO();
            tv.setId(t.getId());
            tv.setTempLabel(t.getTempLabel());
            tv.setSwatchColor(t.getSwatchColor());
            tv.setTileImage(t.getTileImage());
            tv.setFiringDesc(t.getFiringDesc());
            tv.setSortOrder(t.getSortOrder());
            return tv;
        }).toList());
        return vo;
    }
}
