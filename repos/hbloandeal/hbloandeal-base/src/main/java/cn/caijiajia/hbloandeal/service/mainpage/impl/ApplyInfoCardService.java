package cn.caijiajia.hbloandeal.service.mainpage.impl;

import cn.caijiajia.hbloandeal.bo.UserStatusBo;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.vo.ApplyInfoTemplateVo;
import org.springframework.stereotype.Service;

/**
 * 未过审卡片处理
 *
 * @author wangtingting
 */
@Service
public class ApplyInfoCardService {
    private static final String CARD_CONFIG_PREFIX = "#applyStep#";

    public AppMainPageInfo.CardInfo fillAuditCard(ApplyInfoTemplateVo applyInfoTemplateVo, UserStatusBo userStatusBo) {
        String param = userStatusBo.getApplyStep() != null ? userStatusBo.getApplyStep().toString() : "";
        return AppMainPageInfo.CardInfo.builder()
                .buttonName(applyInfoTemplateVo.getButtonName())
                .buttonUrl(applyInfoTemplateVo.getButtonUrl())
                .primaryInfo(applyInfoTemplateVo.getPrimaryInfo().replace(CARD_CONFIG_PREFIX, param))
                .secondaryInfo(applyInfoTemplateVo.getSecondaryInfo())
                .build();
    }
}
