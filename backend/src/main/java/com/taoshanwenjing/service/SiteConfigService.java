package com.taoshanwenjing.service;

import com.taoshanwenjing.entity.SiteConfig;
import com.taoshanwenjing.mapper.SiteConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SiteConfigService {

    private final SiteConfigMapper siteConfigMapper;

    public Map<String, String> getAllAsMap() {
        List<SiteConfig> list = siteConfigMapper.selectList(null);
        Map<String, String> map = new LinkedHashMap<>();
        for (SiteConfig item : list) {
            map.put(item.getConfigKey(), item.getConfigValue());
        }
        return map;
    }
}
