package cn.caijiajia.accountingoperation.integration;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.service.AccountBillWorkShopService;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.CommonRuleElementObject;
import cn.caijiajia.assemble.element.domainobj.channelcore.api.*;

import cn.caijiajia.henginestarter.toolkit.linq.ListUtil;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 配置代理类
 */
@Component
public class ConfigProxy {
    @Autowired
    private Configs configs;
    @Autowired
    private AccountBillWorkShopService accountBillWorkShopService;


    /**
     * 获取人工扣款拆单后不检查渠道列表
     * @return list
     */
    public List<String> getManualDeductSplitAndNotCheckChannels() {
        CommonRuleElementObject commonRule = accountBillWorkShopService.queryCommonRule();
        if (Objects.isNull(commonRule) || CollectionUtils.isEmpty(commonRule.getManualDeductSplitAndNotCheckChannels())) {
            return Collections.emptyList();
        } else {
            return commonRule.getManualDeductSplitAndNotCheckChannels();
        }
    }

    /**
     * 获取人工扣款拆单后不检查渠道列表
     * @return list
     */
    public List<String> getOfflineSplitAndNotCheckChannels() {
        CommonRuleElementObject commonRule = accountBillWorkShopService.queryCommonRule();
        if (Objects.isNull(commonRule) || CollectionUtils.isEmpty(commonRule.getOfflineSplitAndNotCheckChannels())) {
            return Collections.emptyList();
        } else {
            return commonRule.getOfflineSplitAndNotCheckChannels();
        }
    }
}
