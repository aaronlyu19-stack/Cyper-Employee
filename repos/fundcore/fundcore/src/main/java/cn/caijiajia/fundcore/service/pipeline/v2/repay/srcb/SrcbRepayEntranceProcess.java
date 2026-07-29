package cn.caijiajia.fundcore.service.pipeline.v2.repay.srcb;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class SrcbRepayEntranceProcess extends AutoNameProcess<RepayTransBo> {
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;


    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        RepayReq req = repayTransBo.getRepayReq();
        String repayNo = sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY);

        repayTransBo.setRepayApplyNo(repayNo);
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(req.getStagePlans().get(0).getStageOrderNo());
        repayTransBo.setLoanNo(stageOrder.getLoanReceiptNo());
        repayTransBo.setOrderNo(stageOrder.getStageOrderNo());
        repayTransBo.getDataJson().put("transSerial", stageOrder.getTransSerial());
        repayTransBo.getDataJson().put("reyType", getRepayType(stageOrder, repayTransBo));
        repayTransBo.setUid(stageOrder.getUid());
        repayTransBo.getRepayReq().setCardNo(stageOrder.getLendCardNo());
        repayTransBo.setBizSerial(repayTransBo.getRepayReq().getBizSerial());
        repayTransBo.setAssetId(stageOrder.getAssetId());
        //更新translog
        createRepayTransLog(repayTransBo, stageOrder);
        return createSuccessProcessResult();
    }

    private String getRepayType(StageOrder stageOrder, RepayTransBo repayTransBo) {
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrder.getStageOrderNo(), repayTransBo.getStageNoList().get(0));
        String repayType = "02";
        if (stagePlan.getHbRepaidTime() != null) {
            Date hbRepaidTime = new DateTime(stagePlan.getHbRepaidTime()).minusDays(configs.getFundcoreRepayGracePeriod().get(repayTransBo.getBank())).toDate();
            List<Integer> integerList = getStageNoList(repayTransBo, stageOrder);
            if (!CollectionUtils.isEmpty(integerList) && integerList.get(0).equals(stagePlan.getTotalStage()) && stagePlan.getRepayDate().after(new Date())) {
                repayType = "01";
            }
//            else if (DateUtils.compareDate(stagePlan.getRepayDate(), hbRepaidTime) < 0) {
//                repayType = "03";
//            }
        }
        return repayType;
    }

    private void createRepayTransLog(RepayTransBo repayTransBo, StageOrder stageOrder) {
        List<Integer> integerList = getStageNoList(repayTransBo, stageOrder);
        if (CollectionUtils.isEmpty(integerList)) {
            integerList = Lists.newArrayList(repayTransBo.getStageNoList().get(0));
        }
        TransLog settleLog = new TransLog();
        settleLog.setTransSerial(UUID.randomUUID().toString());
        settleLog.setBizSerial(repayTransBo.getBizSerial());
        settleLog.setUid(stageOrder.getUid());
        settleLog.setStageOrderNo(stageOrder.getStageOrderNo());
        settleLog.setBeginStage(Collections.min(integerList));
        settleLog.setEndStage(Collections.max(integerList));
        settleLog.setTransType(TranType.REPAY.toString());
        settleLog.setSubTransType(repayTransBo.getBank() + "_" + TranType.REPAY.toString());
        settleLog.setResult(TransResultStatus.UNKNOWN.toString());
        settleLog.setBank(repayTransBo.getBank());
        settleLog.setDeductChannel(RepayChannelEnum.PAYMENT.toString());
        settleLog.setAssetId(stageOrder.getAssetId());
        this.transLogService.insertSelective(settleLog);
    }

    public List<Integer> getStageNoList(RepayTransBo repayTransBo, StageOrder stageOrder) {
        return stagePlanService.getStageNoList(repayTransBo.getStageNoList().get(0),stageOrder);
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
