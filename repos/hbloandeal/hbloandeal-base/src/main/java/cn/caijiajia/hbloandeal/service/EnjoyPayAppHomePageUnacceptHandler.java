package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.bo.UserStatusBo;
import cn.caijiajia.hbloandeal.common.bo.EnjoyPayAppHomePageInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.EnjoyPayAppHomePageUnacceptCardConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;


/**
 * 获取还享花独立APP主页-未过审用户卡片信息
 *
 * @author gyk
 */
@Service
public class EnjoyPayAppHomePageUnacceptHandler {

    private static final String CARD_CONFIG_PREFIX = "#applyStep#";

    @Autowired
    private Configs configs;

    public EnjoyPayAppHomePageInfo.CardInfo auditCardFillHandler(UserStatusBo userStatusBo) {
        Map<String, EnjoyPayAppHomePageUnacceptCardConfig> applyInfoTemplateVoMap = configs.getUnacceptedCardConfig();
        EnjoyPayAppHomePageUnacceptCardConfig applyInfoTemplateVo = applyInfoTemplateVoMap.get(userStatusBo.getUserStatus().name());

        String param = userStatusBo.getApplyStep() != null ? userStatusBo.getApplyStep().toString() : "";
        return EnjoyPayAppHomePageInfo.CardInfo.builder()
                .cardLogoUrl(applyInfoTemplateVo.getCardLogoUrl())
                .topInfo(applyInfoTemplateVo.getTopInfo())
                .buttonName(applyInfoTemplateVo.getButtonName())
                .buttonUrl(applyInfoTemplateVo.getButtonUrl())
                .primaryInfo(applyInfoTemplateVo.getPrimaryInfo().replace(CARD_CONFIG_PREFIX, param))
                .secondaryInfo(applyInfoTemplateVo.getSecondaryInfo())
                .topInfo(applyInfoTemplateVo.getTopInfo())
                .build();

    }

}
