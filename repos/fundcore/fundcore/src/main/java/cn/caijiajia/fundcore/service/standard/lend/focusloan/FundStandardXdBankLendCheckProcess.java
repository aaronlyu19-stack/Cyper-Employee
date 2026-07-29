package cn.caijiajia.fundcore.service.standard.lend.focusloan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditCommonResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.credit.CustomerLimitGroupLevelInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundgw.CreditLimitAdjustReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.monitor.LogMonitorEnum;
import cn.caijiajia.fundcore.service.focusloan.FocusLoanXdCreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.AccountLimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.LogMonitorUtil;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 小贷查询资方额度与借款额度比较，
 * 借款额度 > 可用额度，则进行调额
 *
 * @author 黄士民
 * @date 2024/9/30 15:25
 */
@Slf4j
@Service
public class FundStandardXdBankLendCheckProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private AccountLimitQueryService accountLimitQueryService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private FocusLoanXdCreditLimitService focusLoanXdCreditLimitService;
    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private StandardGrayChecker standardGrayChecker;
    @Autowired
    private Configs configs;
    private static final String GRAY_FLAG = "focusLoanXdUseProductLimit";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        LendForm lendForm = lendTransBo.getLendForm();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());

        AccountInfoResp accountInfo = accountLimitQueryService.getAccountInfo(creditInfo);

        CustomerLimitGroupLevelInfo customerLimitGroupLevelInfo = focusLoanXdCreditLimitService.queryCustomerLimitGroupLevelInfo(lendForm.getUid(), lendForm.getBizType());

        if (accountInfo == null || customerLimitGroupLevelInfo == null) {
            return createPausedProcessResult("获取额度系统数据失败");
        }

        // === REQ-34370: 小贷在贷余额超限校验 + 可用额度校验（灰度开关控制） ===
        QuotaHandleResult balanceExceedResult = focusLoanXdCreditLimitService.checkXdLendBalanceExceed(
                lendForm.getBank(), lendForm.getUid(), lendForm.getAssetId(), accountInfo, lendForm.getAmount());
        if (balanceExceedResult != null) {
            processContext.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.FAIL);
            processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
            lendTransBo.getLendProcess().setLendResult(balanceExceedResult);
            return createSuccessProcessResult();
        }
        // === END REQ-34370 ===

        // 借款金额 < 小贷可用额度 直接去借款
        if (lendForm.getAmount() <= accountInfo.getAvailAmount()) {
            return createSuccessProcessResult();
        }

        CreditLimitAdjustReq creditLimitAdjustReq = buildAdjustReq(customerLimitGroupLevelInfo, creditInfo, lendForm);
        CreditCommonResult creditCommonResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.CREDIT_LIMIT_ADJUST, JSONObject.toJSONString(creditLimitAdjustReq), CreditCommonResult.class);

        if (creditCommonResult != null && BIZ_FINALLY_STATUS.contains(creditCommonResult.getStatus())
                && creditCommonResult.getCreditAvailableLimit() >= lendForm.getAmount()) {
            // 还需要更新额度
            CreditInfoWithBLOBs creditInfoWithBLOBs = new CreditInfoWithBLOBs();
            creditInfoWithBLOBs.setId(creditInfo.getId());
            creditInfoWithBLOBs.setCreditLimit(creditCommonResult.getCreditLimit());
            creditInfoWithBLOBs.setCreditAvailableLimit(creditCommonResult.getCreditAvailableLimit());
            creditInfoService.updateByPrimaryKeySelective(creditInfoWithBLOBs);
            return createSuccessProcessResult();
        }

        // 添加日志监控
        LogMonitorUtil.monitor(LogMonitorEnum.XD_LEND_ADJUST_LIMIT_ERROR, lendTransBo.getBizSerial());
        return createPausedProcessResult("调额申请失败，待重试");
    }

    /**
     * 构建调额请求参数
     *
     * @param customerLimitGroupLevelInfos
     * @param creditInfo
     * @return
     */
    private CreditLimitAdjustReq buildAdjustReq(CustomerLimitGroupLevelInfo customerLimitGroupLevelInfos,
                                                CreditInfo creditInfo, LendForm lendForm) {
        JSONObject dataJson = new JSONObject();
        // 还享花类型 取资金配置中心产品额度乘以倍数
        if (standardGrayChecker.support(GRAY_FLAG, lendForm.getBank(), lendForm.getUid(), lendForm.getAssetId())) {
            Integer dockingRiskLimit = 0;
            try {
                dockingRiskLimit = creditAccountFeignClient.getDockingRiskLimit(lendForm.getUid(), lendForm.getBank(),
                        lendForm.getAssetId(), lendForm.getAmount());
            } catch (Exception e) {
                log.error("获取资方额度失败", e);
            }
            if (dockingRiskLimit > 0) {
                customerLimitGroupLevelInfos.setLimit(dockingRiskLimit);
            }
        }
        dataJson.put("customerLimitGroupLevel", customerLimitGroupLevelInfos);
        // 调用风险调额接口
        // 流水号生成
        String seqNo = sequenceUtil.getSeqNo(creditInfo.getChannel(), BizSupportEnum.PROMOTE_LIMIT);
        return CreditLimitAdjustReq.builder()
                .adjustCreditLimit(customerLimitGroupLevelInfos.getLimit())
                .creditInfo(creditInfo)
                .dataJson(dataJson)
                .applyNo(seqNo)
                .build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
