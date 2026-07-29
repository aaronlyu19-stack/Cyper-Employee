package cn.caijiajia.fundcore.service.pipeline.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.LendSuccessUpdateBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrderExtendInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.mapper.StageOrderExtendInfoMapper;
import cn.caijiajia.fundcore.service.fundcore.common.CreditChangeService;
import cn.caijiajia.fundcore.service.fundcore.common.LendLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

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
public class LendSuccessProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private LendLogService lendLogService;

    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    @Autowired
    private CreditChangeService creditChangeService;

    @Autowired
    private StageOrderExtendInfoMapper stageOrderExtendInfoMapper;


    /**
     * 放款成功
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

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
                        .availLimtiAmt(quotaHandleResult.getAvailLimitAmt())//厦门放款查询时如返回可用额度
                        .merchDate(quotaHandleResult.getApplyDate())
                        .build();

                lendLogService.updateSuccessLendInfo(updateBo, lendTransBo, lendTransBo.getLendForm());

                saveStageOrderExtendInfoSpecial(lendTransBo, new HashMap());
                // 额度同步
                creditChangeService.syncCreditLimitByLend(updateBo);

                operatorDataBaseFactory.findConcreteService(lendTransBo.getBank()).doAfterLendSuccess(processContext);

                // 放款阶段
                lendTransBo.setBizSupport(BizSupportEnum.LEND);
                // 设置输入项，重试查询
                processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.SUCCESS);
                processContext.addFact(DecisionInputConstant.FACT_LEND_UPDATE_STATUS, StatusEnum.SUCCESS);
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            } catch (Exception e) {
                log.warn(String.format("用户%s的放款订单%s更新放款状态失败", uid, orderNo), e);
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
     * @param rsvmap
     */
    public void saveStageOrderExtendInfoSpecial(LendTransBo lendTransBo, Map rsvmap) {
        try {
            if (!BankEnum.YGXJCFC.name().equals(lendTransBo.getLendForm().getBank())) {
                return;
            }
            Map paramsMap = new HashMap();
            LendForm lendForm = lendTransBo.getLendForm();
            String uid = lendForm.getUid();
            String orderNo = lendForm.getStageOrderNo();
            // LPR浮动费率信息
//            StageOrder order=stageOrderService.getStageOrderByStageOrderNo(orderNo);
            LendProcessParam lendProcessParam = lendTransBo.getLendProcess();
            if (lendProcessParam == null) {
                log.warn("YGXJCFC-lendProcessParam is null,{}", JSONObject.toJSONString(lendTransBo));
                return;
            }
            QuotaHandleResult lendResult1 = lendProcessParam.getLendResult();
            Map<String, String> lendExtParam = lendResult1.getLendExtParam();
            StageOrderExtendInfo stageOrderExtendInfo = StageOrderExtendInfo.builder()
                    .baseRate(lendExtParam.get("lprPricing"))
                    .publishDate(lendExtParam.get("lprReleaseDate"))
                    .build();

            paramsMap.put("uid", uid);//用户标识uid
            paramsMap.put("stage_order_no", orderNo);//订单号
            paramsMap.put("extend_info", JSONObject.toJSONString(lendExtParam));
            paramsMap.put("rsv1", rsvmap.get("rsv1"));
            paramsMap.put("rsv2", rsvmap.get("rsv2"));
            paramsMap.put("rsv3", rsvmap.get("rsv3"));
            paramsMap.put("rsv4", rsvmap.get("rsv4"));
            paramsMap.put("rsv5", rsvmap.get("rsv5"));
            int count = stageOrderExtendInfoMapper.selectStageOrderExtendInfo(orderNo);
            log.info("saveStageOrderExtendInfoSpecial=" + JSONObject.toJSONString(stageOrderExtendInfo));
            if (count > 0) {
                stageOrderExtendInfoMapper.updateStageOrderExtendInfo(paramsMap, stageOrderExtendInfo);
                log.info("paramsMap={}，stageOrderContractMapper更新从redis中获取的lpr信息,stageOrderExtendInfo={}", paramsMap, stageOrderExtendInfo);
            } else {
                stageOrderExtendInfoMapper.insertStageOrderExtendInfo(paramsMap, stageOrderExtendInfo);
                log.info("paramsMap={}，stageOrderContractMapper保存从redis中获取的lpr信息,stageOrderExtendInfo={}", paramsMap, stageOrderExtendInfo);
            }
        } catch (Exception e) {
            log.warn("lendTransBo={}，获取redis中lpr费率为异常，mssage={}", JSONObject.toJSONString(lendTransBo), e);
        }
    }
}
