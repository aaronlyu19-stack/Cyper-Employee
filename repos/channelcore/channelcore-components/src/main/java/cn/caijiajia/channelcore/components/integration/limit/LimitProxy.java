package cn.caijiajia.channelcore.components.integration.limit;

import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.credit.AccountBalanceDetailBO;
import cn.caijiajia.channelcore.components.domain.limit.AdjustCreditLimitsBO;
import cn.caijiajia.channelcore.components.domain.limit.CreditLimitBO;
import cn.caijiajia.channelcore.components.service.limit.LimitConverter;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.riskaccountengine.common.req.standard.BatchAdjustLimitReq;
import cn.caijiajia.riskaccountengine.common.req.standard.GetLimitsByNodeCodeReq;
import cn.caijiajia.riskaccountengine.common.resp.standard.AdjustNodeResp;
import cn.caijiajia.riskaccountengine.common.resp.standard.GetLimitV2Resp;
import cn.caijiajia.riskaccountengine.feignclient.LimitFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/9/26 11:19
 */
@Service
@Slf4j
public class LimitProxy {

    @Autowired
    private LimitFeignClient limitFeignClient;

    @Autowired
    private LimitConverter limitConverter;

    public List<CreditLimitBO> getCreditLimitList(String uid, List<String> nodeList, Map<String, String> nodeToProductMap) {

        try {
            GetLimitsByNodeCodeReq getLimitsByNodeCodeReq = limitConverter.getGetLimitsByNodeCodeReq(uid, nodeList);
            List<GetLimitV2Resp> getLimitV2Resp = limitFeignClient.listLimitsNodeCodes(getLimitsByNodeCodeReq);
            return limitConverter.convertCreditLimitList(getLimitV2Resp, nodeToProductMap);
        } catch (Exception e) {
            Checker.throwSeverException(ChannelBusinessErrorEnum.SERVICE_ERROR, "请求异常");
            return null;
        }

    }


    public void accountAdjustSubmit(AdjustCreditLimitsBO adjustCreditLimitsBO, ChannelConfigBo channelConfigBo) {

        try {
            BatchAdjustLimitReq batchAdjustLimitReq = limitConverter.getBatchAdjustLimitReq(adjustCreditLimitsBO, channelConfigBo);
            List<AdjustNodeResp> adjustNodeRespList = limitFeignClient.batchAdjustCreditLimit(batchAdjustLimitReq);

            // 开户后额度信息
            adjustCreditLimitsBO.setCreditLimitList(buildCreditLimitBOList(adjustCreditLimitsBO, adjustNodeRespList));
        } catch (Exception e) {
            Checker.throwSeverException(ChannelBusinessErrorEnum.SERVICE_ERROR, "请求异常");
        }
    }

    private List<CreditLimitBO> buildCreditLimitBOList(AdjustCreditLimitsBO adjustCreditLimitsBO, List<AdjustNodeResp> adjustNodeRespList) {
        List<AccountBalanceDetailBO> accountBalanceDetailList = adjustCreditLimitsBO.getAccountBalanceDetailList();
        List<String> productList = accountBalanceDetailList.stream().map(AccountBalanceDetailBO::getProduct).collect(Collectors.toList());
        Map<String, String> nodeToProductMap = productList.stream().collect(Collectors.toMap(limitConverter::convertNodeCodeFromProduct, Function.identity()));
        return limitConverter.convertCreditLimitBoList(adjustNodeRespList, nodeToProductMap);
    }

}
