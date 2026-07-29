package cn.caijiajia.fundcore.service.standard.repay.bank.spd;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.RepayExtParamConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CommonRepayCheckService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
@Slf4j
public class FundStandardOutSpdRepayTrialProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private CommonRepayCheckService commonRepayCheckService;
    @Autowired
    private SequenceUtil sequenceUtil;

    private static final String REPAY_CHECK_FAIL = "还款校验不通过";
    private static final String COLON = ":";


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            Map<String, String> repayExtParam = repayTransBo.getRepayExtParam() == null ? new HashMap<>() : repayTransBo.getRepayExtParam();
            RepayReq repayReq = repayTransBo.getRepayReq();
            TransCodeEnum transCode = null;
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayReq.getOrderNo());
            // 针对还款日还款是否调用资方试算的配置
            if (CollectionUtils.isNotEmpty(repayTransBo.getStageNoList()) && repayTransBo.getStageNoList().size() == 1) {
                StagePlan plan = stagePlanService.getStagePlanByStage(repayTransBo.getOrderNo(), repayTransBo.getStageNoList().get(0));
                int compareValue = DateUtils.compareDate(LocalDateUtils.localDate2Date(LocalDate.now()), plan.getRepayDate());
                if (compareValue == 1) {
                    StagePlan lastStage = stagePlanService.getStagePlanByStage(repayTransBo.getOrderNo(), stageOrder.getTotalStage());
                    repayExtParam.put(RepayExtParamConstant.SDP_REPAY_START_DATE, DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD));
                    repayExtParam.put(RepayExtParamConstant.SDP_REPAY_END_DATE, DateUtils.dateToString(lastStage.getRepayDate(), DateStyle.YYYYMMDD));
                    // 逾期试算
                    transCode = TransCodeEnum.REPAY_TRIAL_V2;
                }
            }

            repayTransBo.setRepayExtParam(repayExtParam);
            // 是否提前结清试算
            if (transCode == null) {
                transCode = commonRepayCheckService.isSettleAdvance(repayTransBo) ? TransCodeEnum.REPAY_TRIAL : null;
            }
            if (transCode == null) {
                return createSuccessProcessResult();
            }
            repayExtParam.put(RepayExtParamConstant.SDP_TRIAL_FLAG, transCode.name());
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayReq.getOrderNo(), repayTransBo.getStageNoList());
            repayTransBo.setStagePlans(stagePlans);

            repayTransBo.setRequestNo(sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY_TRIAL));

            RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(),
                    transCode,
                    JSON.toJSONString(repayTransBo),
                    RepayTrialResp.class);

            return buildRepayTrialStatus(repayTransBo, repayTrialResp, processContext);

        } catch (Exception e) {
            log.warn(REPAY_CHECK_FAIL, e);
            RepayResult result = RepayResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(REPAY_CHECK_FAIL + COLON + e.getMessage())
                    .build();
            repayTransBo.setRepayResult(result);
            return createPausedProcessResult("浦发试算返回异常");
        }
    }

    private ProcessResult buildRepayTrialStatus(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp, ProcessContext<RepayTransBo> processContext) {
        if (!Objects.equals(StatusEnum.SUCCESS, repayTrialResp.getStatus())) {
            RepayResult result = RepayResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(repayTrialResp.getRetMsg())
                    .build();
            repayTransBo.setRepayResult(result);
            return createPausedProcessResult("浦发试算返回异常");
        }
        repayTransBo.setRepayTrialResp(repayTrialResp);
        repayTransBo.setAmount(repayTrialResp.getTrialAmount() != null ? repayTrialResp.getTrialAmount().intValue() : null);
        return createSuccessProcessResult();

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
