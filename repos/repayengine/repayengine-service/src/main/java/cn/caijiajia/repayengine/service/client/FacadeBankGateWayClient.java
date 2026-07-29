package cn.caijiajia.repayengine.service.client;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.client.feign.FocusLoanCoreClient;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 资方接口门面，如若直接使用资方接口时，请使用{@link BankGateWayClient}; 如若需要包装不同的API提供方，或者做一些针对资方的兼容逻辑，请使用该类
 *
 * @author liMingLiang
 * @date 2021/1/5
 */
@Service
public class FacadeBankGateWayClient {

    @Autowired
    private FocusLoanCoreClient focusLoanCoreClient;
    @Autowired
    private BankGateWayClient bankGateWayClient;
    @Autowired
    private ConfigFunctions configFunctions;

    /**
     * 获取资金账还款计划列表
     */
    public List<BankStageOrderBo> getBankStageOrderBoList(String uid, BankEnum assetBank, String assetId, List<String> stageOrderNoList, List<String> stagePlanNoList) {
        if (assetBank == BankEnum.FOCUS_LOAN) {
            if (configFunctions.focusLoanCore(assetBank, assetId)) {
                return focusLoanCoreClient.getStageOrderList(stageOrderNoList, stagePlanNoList);
            }
        } else {
            return bankGateWayClient.getStageOrderList(GetStageOrderReq.builder()
                    .orderNoList(stageOrderNoList)
                    .bank(assetBank.name())
                    .uid(uid)
                    .build());
        }
        return Lists.newArrayList();
    }

    /**
     * 获取资金账还款计划
     */
    public Optional<BankStageOrderBo> getBankStageOrderBo(String uid, BankEnum assetBank, String assetId, String stageOrderNo) {
        if (assetBank == BankEnum.FOCUS_LOAN) {
            if (configFunctions.focusLoanCore(assetBank, assetId)) {
                return Optional.ofNullable(focusLoanCoreClient.getStageOrder(uid, stageOrderNo));
            }
        }
        return Optional.empty();
    }
}
