package cn.caijiajia.hbloandeal.service.mainpage;

import cn.caijiajia.hbloandeal.bo.UserStatusBo;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.vo.ApplyInfoTemplateVo;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.resp.LimitDetailResp;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author shehong
 * @date 2019/1/22
 * 首页下拉展示信息
 */
@Service
public class TopTipInfoHandler {

    private static final String CARD_CONFIG_PREFIX = "#availableLimit#";

    private static final String APPLY_STEP_PREFIX = "#applyStep#";

    @Autowired
    private Configs configs;

    public AppMainPageInfo.CardInfo getAcceptedTopTipInfo(LimitDetailResp limitDetailResp) {
        if(MapUtils.isEmpty(limitDetailResp.getBizTypeLimitMap())){
            return null;
        }
        Map<String, BizTypeLimit> limitMap = limitDetailResp.getBizTypeLimitMap();
        BizTypeLimit btLimit = limitMap.get(BusinessTypeEnum.BALANCE_TRANSFER.name());
        BizTypeLimit cashLimit = limitMap.get(BusinessTypeEnum.CASH.name());
        Map<String, ApplyInfoTemplateVo> topInfoConfig = configs.getAcceptedTopInfoConfig();
        String avalibleStr;
        if (btLimit != null && btLimit.getTotalLimit() != null && btLimit.getTotalLimit().getLimit() > 0) {
            ApplyInfoTemplateVo templateVo = topInfoConfig.get(BusinessTypeEnum.BALANCE_TRANSFER.name());
            avalibleStr = TradeUtils.decimalFormatFromFen(btLimit.getTotalLimit().getAvailableLimit());
            return AppMainPageInfo.CardInfo.builder()
                    .primaryInfo(templateVo.getPrimaryInfo())
                    .secondaryInfo(templateVo.getSecondaryInfo().replace(CARD_CONFIG_PREFIX, avalibleStr))
                    .buttonName(templateVo.getButtonName())
                    .buttonUrl(templateVo.getButtonUrl()).build();
        }
        if (cashLimit != null && cashLimit.getTotalLimit() != null && cashLimit.getTotalLimit().getLimit() > 0) {
            ApplyInfoTemplateVo templateVo = topInfoConfig.get(BusinessTypeEnum.CASH.name());
            avalibleStr = TradeUtils.decimalFormatFromFen(cashLimit.getTotalLimit().getAvailableLimit());
            return AppMainPageInfo.CardInfo.builder()
                    .primaryInfo(templateVo.getPrimaryInfo())
                    .secondaryInfo(templateVo.getSecondaryInfo().replace(CARD_CONFIG_PREFIX, avalibleStr))
                    .buttonName(templateVo.getButtonName())
                    .buttonUrl(templateVo.getButtonUrl()).build();
        }
        return null;
    }

    public AppMainPageInfo.CardInfo getUnAcceptedTopTipInfo(UserStatusBo userStatusBo) {
        Map<String, ApplyInfoTemplateVo> topInfoConfig = configs.getUnAcceptedTopInfoConfig();
        ApplyInfoTemplateVo topTemplate = topInfoConfig.get(userStatusBo.getUserStatus().name());
        String param = userStatusBo.getApplyStep() != null ? userStatusBo.getApplyStep().toString() : "";
        if (topTemplate != null) {
            return AppMainPageInfo.CardInfo.builder()
                    .buttonName(topTemplate.getButtonName())
                    .buttonUrl(topTemplate.getButtonUrl())
                    .primaryInfo(topTemplate.getPrimaryInfo().replace(APPLY_STEP_PREFIX, param))
                    .secondaryInfo(topTemplate.getSecondaryInfo()).build();
        }
        return null;

    }

}
