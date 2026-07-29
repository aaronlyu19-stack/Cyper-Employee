package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.LendSuccessUpdateBo;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrderExtendInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditChangeService;
import cn.caijiajia.fundcore.service.fundcore.common.LendLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderExtendInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardFundFlowControlProcess;
import cn.caijiajia.fundcore.service.standard.esign.FundStandardContractObtainDataService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 更新放款成功结果process
 *
 * @Author wangjingyuan
 * @Date 2019-04-16 20:55
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_COMPLETE)
public class FundStandardLendSuccessProcess extends AbstractStandardFundFlowControlProcess<LendTransBo> {

    @Autowired
    private LendLogService lendLogService;

    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    @Autowired
    private CreditChangeService creditChangeService;

    @Autowired
    private FundStandardContractObtainDataService fundStandardContractObtainDataService;

    @Autowired
    private StageOrderExtendInfoService stageOrderExtendInfoService;

    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.LEND, FundTransFLowStatusEnum.DONE);
    }

    /**
     * 放款成功
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String orderNo = lendForm.getStageOrderNo();

        QuotaHandleResult quotaHandleResult = lendTransBo.getLendProcess().getLendResult();
        if (quotaHandleResult == null) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-放款非成功状态");
        } else if (quotaHandleResult.getStatus() != StatusEnum.SUCCESS) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-放款非失败状态");
        } else {
            try {
                // 更新放款状态
                String assetId = lendTransBo.getLendProcess().getLendResult().getAssetId();
                LendSuccessUpdateBo updateBo = LendSuccessUpdateBo.builder()
                        .bizSerial(lendForm.getBizSerial()).orderNo(lendForm.getStageOrderNo())
                        .uid(lendForm.getUid()).bank(lendForm.getBank())
                        .assetId(assetId != null ? assetId : lendForm.getAssetId()) //如果返回assetId不为空,取返回值，如果为空,取上游值
                        .loanNo(lendTransBo.getLendProcess().getLoanNo())
                        .amount(lendForm.getAmount())
                        .merchDate(quotaHandleResult.getApplyDate())
                        .build();

                lendLogService.updateSuccessLendInfo(updateBo, lendTransBo, lendForm);

                // 额度同步
                creditChangeService.syncCreditLimitByLend(updateBo);

                operatorDataBaseFactory.findConcreteService(lendTransBo.getBank()).doAfterLendSuccess(processContext);
                //  放款查询接口中保存lpr及资金成本费率（年）
                saveStageOrderExtendInfo(lendTransBo, Optional.ofNullable(lendTransBo.getLendProcess()).map(pro -> pro.getLendResult()).orElse(null), new HashMap(8));
                // 设置输入项，重试查询
                processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.SUCCESS);
                processContext.addFact(DecisionInputConstant.FACT_LEND_UPDATE_STATUS, StatusEnum.SUCCESS);
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            } catch (Exception e) {
                log.warn("用户放款订单更新放款状态失败,uid={},orderNo={},bizSerial={}", uid, orderNo, lendForm.getBizSerial(), e);
                // 设置输入项，重试查询
                processContext.addFact(DecisionInputConstant.FACT_LEND_UPDATE_STATUS, StatusEnum.PROCESS);
                return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
            }
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 保存lpr订单协议相关信息进数据库
     *
     * @param lendTransBo
     * @param rsvMap
     */
    private void saveStageOrderExtendInfo(LendTransBo lendTransBo, QuotaHandleResult lendResult, Map rsvMap) {
        Map paramsMap = new HashMap(8);
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String orderNo = lendForm.getStageOrderNo();
        try {
            // LPR浮动费率信息
            LprQueryResult lprResult = fundStandardContractObtainDataService.getLprInfoDefault(lendTransBo);
            if (Optional.ofNullable(lprResult).isPresent()) {
                StageOrderExtendInfo stageOrderExtendInfo = StageOrderExtendInfo.builder()
                        .baseRate(lprResult.getBaseRate())
                        .fiveBaseRate(lprResult.getFiveBaseRate())
                        .lprEndDate(lprResult.getLprEndDate())
                        .effDate(lprResult.getEffDate())
                        .fivePublishDate(lprResult.getFivePublishDate())
                        .publishDate(lprResult.getPublishDate())
                        .build();

                paramsMap.put("uid", uid);
                paramsMap.put("stage_order_no", orderNo);
                if (lendResult != null && !MapUtils.isEmpty(lendResult.getLendExtParam())) {
                    paramsMap.put("extend_info", JSONObject.toJSONString(lendResult.getLendExtParam()));
                }
                paramsMap.put("rsv1", lendForm.getBank());
                paramsMap.put("rsv2", rsvMap.get("rsv2"));
                paramsMap.put("rsv3", rsvMap.get("rsv3"));
                paramsMap.put("rsv4", rsvMap.get("rsv4"));
                paramsMap.put("rsv5", rsvMap.get("rsv5"));
                int count = stageOrderExtendInfoService.getStageOrderExtendInfoCountByOrderNo(orderNo);
                String type = count > 0 ? StageOrderExtendInfoService.OPERATE_UPDATE : StageOrderExtendInfoService.OPERATE_SAVE;
                stageOrderExtendInfoService.saveOrUpdate(paramsMap, stageOrderExtendInfo, type);
            }
        } catch (Exception e) {
            log.warn("bank={}，assetId={}，获取redis中lpr费率为异常，mssage={}", lendForm.getBank(), lendForm.getAssetId(), e.getMessage());
        }
    }
}
