package cn.caijiajia.channelcore.components.service.limit;


import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.limit.AdjustCreditLimitsBO;
import cn.caijiajia.channelcore.components.domain.limit.CreditLimitBO;
import cn.caijiajia.channelcore.components.integration.limit.LimitProxy;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author: Xia Yu
 * @Description: 授信通用服务
 * @Date:Create: in 2024/8/26 09:54
 */
@Service
public class LimitIntegrationService {


    @Autowired
    private LimitProxy limitProxy;

    @Autowired
    private LimitConverter limitConverter;

    @Autowired
    private LimitCheckService limitCheckService;

    @Resource
    private ConfigIntegrationService configIntegrationService;

    /**
     * 获取额度列表
     * @param uid uid
     * @param productList 产品列表
     * @return list
     */
    public List<CreditLimitBO> getCreditLimitList(String uid, List<String> productList) {
        Map<String, String> nodeToProductMap = productList.stream().collect(Collectors.toMap(limitConverter::convertNodeCodeFromProduct, Function.identity()));
        List<String> nodeList = new ArrayList<>(nodeToProductMap.keySet());
        return limitProxy.getCreditLimitList(uid, nodeList, nodeToProductMap);

    }


    /**
     * 账户调整
     * @param adjustCreditLimitsBO bo
     * @return bo
     */
    public AdjustCreditLimitsBO accountAdjustSubmit(AdjustCreditLimitsBO adjustCreditLimitsBO) {
        // 幂等校验
        limitCheckService.checkApply(adjustCreditLimitsBO);
        ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(adjustCreditLimitsBO.getChannel());
        // 开户
        limitProxy.accountAdjustSubmit(adjustCreditLimitsBO, channelConfigBo);
        // 保存记录
        return adjustCreditLimitsBO;
    }
}
