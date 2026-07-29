package cn.caijiajia.fundcore.service.standard.lend.fmbank;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.*;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundgw.CreditLimitAdjustQueryReq;
import cn.caijiajia.fundcore.bo.operationlog.OperationLogDto;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.infrustracture.mq.producer.EventTrackingProducer;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.OperationLogService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 富民银行,借款前调额结果查询
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class FundStandardOutFmbankAdjustQueryProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    private static final String ADJUST_QUERY_RESP_MSG = "资方调额结果返回，code是%s，msg是%s";

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private Configs configs;
    @Autowired
    private OperationLogService operationLogService;
    @Autowired
    private BankInfoConfigs bankInfoConfigs;
    @Autowired
    private EventTrackingProducer eventTrackingProducer;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        log.info("富民银行调额调价结果查询Process处理中：uid={}, bizSerial={}", lendTransBo.getUid(), lendTransBo.getLendForm().getBizSerial());

        long startAdjustProcessTime = lendTransBo.getDataJson().getLongValue("startAdjustProcessTime");
        BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig().get(lendTransBo.getBank());
        long adjustLimitTimeLimit = bankInfoConfig.getAdjustLimitTimeLimit();
        if (adjustLimitTimeLimit == 0) {
            adjustLimitTimeLimit = 5;
        }
        //超过时限，直接置为成功
        if (System.currentTimeMillis() - startAdjustProcessTime > adjustLimitTimeLimit * 60 * 1000) {
            return createSuccessProcessResult();
        }

        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(lendTransBo.getUid()).bank(lendTransBo.getBank()).shareGroup(lendTransBo.getShareGroup())
                .assetId(lendTransBo.getAssetId()).build());

        CreditLimitAdjustQueryReq limitAdjustQueryReq = CreditLimitAdjustQueryReq.builder()
                .applyNo(lendTransBo.getDataJson().getString("adjustApplyNo"))
                .creditApplyNo(creditInfo.getRsv1())
                .creditNo(creditInfo.getCreditNo())
                .merchantNo(configs.getBankMerchantNoConfig().get(lendTransBo.getBank()))
                .channel(configs.getChannel().get(lendTransBo.getBank()))
                .dataJson(lendTransBo.getDataJson())
                .build();
        try {
            CreditCommonResult result = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.CREDIT_LIMIT_ADJUST_QUERY,
                    JSONObject.toJSONString(limitAdjustQueryReq), CreditCommonResult.class);
            switch (result.getStatus()) {
                case PROCESS:
                    return createPausedProcessResult("富民银行调额调价结果重新发起查询");
                case SUCCESS:
                    updateCreditLimitByAccountQuery(processContext, lendTransBo, result);
                    break;
                case FAIL, NOT_EXIST:
                    handleAdjustFail(processContext, lendTransBo, result);
                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            log.warn("富民银行调额调价结果查询Process处理中异常：uid={}, bizSerial={}", lendTransBo.getUid(), lendTransBo.getLendForm().getBizSerial(), e);
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 更新额度
     * @param lendTransBo
     */
    private void updateCreditLimitByAccountQuery(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo, CreditCommonResult result) {
        CreditRealAccountResult creditRealAccountResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.QUERY_REAL_ACCOUNT,
                JSONObject.toJSONString(lendTransBo), CreditRealAccountResult.class);
        log.info("账户信息查询接口返回：{}", JSONObject.toJSONString(creditRealAccountResult));
        if (Objects.nonNull(creditRealAccountResult) && StatusEnum.SUCCESS == creditRealAccountResult.getStatus()) {
            CreditInfoWithBLOBs creditInfoWithBLOBs = creditInfoService.queryCreditInfoWithBLOBs(lendTransBo.getCreditInfoCondition());
            if (Objects.nonNull(creditInfoWithBLOBs)) {
                CreditInfoWithBLOBs updateCreditInfo = new CreditInfoWithBLOBs();
                updateCreditInfo.setId(creditInfoWithBLOBs.getId());
                updateCreditInfo.setCreditStatus(creditRealAccountResult.getRealAccountStatus());//授信状态
                updateCreditInfo.setCreditLimit(creditRealAccountResult.getCreditLimit().intValue());//授信额度
                updateCreditInfo.setCreditAvailableLimit(creditRealAccountResult.getAvailableLimit().intValue());//可用額度
                updateCreditInfo.setCreditAt(DateUtils.stringToDate(creditRealAccountResult.getLimitEffectiveDate()));//额度生效日期
                updateCreditInfo.setRsv2(creditRealAccountResult.getLimitExpireDate());//到期日
                creditInfoService.updateCreditInfoById(updateCreditInfo);
            }

            //调额日志修改为成功
            OperationLogDto operationLogDto = operationLogService.getOperationLogByBizSerial(lendTransBo.getDataJson().getString("adjustApplyNo"), OperationLogBizTypeEnum.CREDIT_LIMIT_ADJUST.name());
            operationLogDto.setDealType(AdjustLimitStatusEnum.SUCCESS.getCode());
            operationLogService.updateOperationLogByBizSerial(operationLogDto);
            eventTrackingProducer.sendAdjustFailedMsg(operationLogDto);
        }
    }

    /**
     * 调额失败处理：operationLog置为失败，继续后续流程
     * 更新OperationLog调额结果
     * @param processContext
     * @param lendTransBo
     * @param result
     */
    private void handleAdjustFail(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo, CreditCommonResult result) {

        OperationLogDto operationLogDto = operationLogService.getOperationLogByBizSerial(lendTransBo.getDataJson().getString("adjustApplyNo"), OperationLogBizTypeEnum.CREDIT_LIMIT_ADJUST.name());
        operationLogDto.setDealType(AdjustLimitStatusEnum.FAIL.getCode());
        operationLogService.updateOperationLogByBizSerial(operationLogDto);
        String info = String.format(ADJUST_QUERY_RESP_MSG, result.getRetCode(), result.getRetMsg());
        operationLogDto.setRsv3(info);
        eventTrackingProducer.sendAdjustFailedMsg(operationLogDto);
    }
}
