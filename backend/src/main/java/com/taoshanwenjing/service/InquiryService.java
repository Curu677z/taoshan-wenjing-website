package com.taoshanwenjing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taoshanwenjing.common.BusinessException;
import com.taoshanwenjing.dto.InquiryCreateRequest;
import com.taoshanwenjing.dto.InquiryFollowRequest;
import com.taoshanwenjing.entity.Inquiry;
import com.taoshanwenjing.mapper.InquiryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class InquiryService {

    private static final Map<String, String> CHANNEL_ENTITY_MAP = Map.of(
            "retail", "宜兴陶山文景文化创意有限公司",
            "custom", "宜兴陶山文景文化创意有限公司",
            "clay", "宜兴市丁蜀镇利平源泥料厂"
    );

    private static final Set<String> VALID_FOLLOW_STATUS = Set.of("pending", "contacted", "quoted", "closed");

    private final InquiryMapper inquiryMapper;

    public Inquiry submitInquiry(InquiryCreateRequest req, String clientIp) {
        String entity = CHANNEL_ENTITY_MAP.get(req.getChannel());
        if (entity == null) {
            throw new BusinessException("无效的咨询通道");
        }
        Inquiry inquiry = new Inquiry();
        inquiry.setChannel(req.getChannel());
        inquiry.setTargetEntity(entity);
        inquiry.setCustomerName(req.getCustomerName().trim());
        inquiry.setContactInfo(req.getContactInfo().trim());
        inquiry.setInterest(req.getInterest());
        inquiry.setPreference(req.getPreference());
        inquiry.setSourceRef(req.getSourceRef());
        inquiry.setMessage(req.getMessage());
        inquiry.setFollowStatus("pending");
        inquiry.setClientIp(clientIp);
        inquiryMapper.insert(inquiry);
        return inquiry;
    }

    public List<Inquiry> listInquiries(String channel, String followStatus) {
        return inquiryMapper.selectList(
                new LambdaQueryWrapper<Inquiry>()
                        .eq(StringUtils.hasText(channel) && !"all".equalsIgnoreCase(channel), Inquiry::getChannel, channel)
                        .eq(StringUtils.hasText(followStatus) && !"all".equalsIgnoreCase(followStatus), Inquiry::getFollowStatus, followStatus)
                        .orderByDesc(Inquiry::getCreatedAt)
                        .orderByDesc(Inquiry::getId)
        );
    }

    public Inquiry updateFollowStatus(Long id, InquiryFollowRequest req) {
        if (!VALID_FOLLOW_STATUS.contains(req.getFollowStatus())) {
            throw new BusinessException("跟进状态仅支持 pending / contacted / quoted / closed");
        }
        Inquiry inquiry = inquiryMapper.selectById(id);
        if (inquiry == null) {
            throw new BusinessException(404, "未找到该条询盘记录");
        }
        inquiry.setFollowStatus(req.getFollowStatus());
        inquiry.setAdminRemark(req.getAdminRemark());
        inquiryMapper.updateById(inquiry);
        return inquiry;
    }
}
