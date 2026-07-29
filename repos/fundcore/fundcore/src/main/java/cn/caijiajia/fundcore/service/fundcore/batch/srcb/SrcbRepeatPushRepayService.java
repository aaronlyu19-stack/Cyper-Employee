package cn.caijiajia.fundcore.service.fundcore.batch.srcb;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class SrcbRepeatPushRepayService extends LimitQueryService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public Integer getCount(Date date) {
        return transLogMapper.countByExample(createTransLogExample(date));
    }

    public void execute(Date date) {
        execute0(date);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        TransLogExample transLogExample = createTransLogExample(date);
        transLogExample.setOrderByClause("id limit " + begin + "," + limit);
        List<TransLog> transLogList = transLogMapper.selectByExample(transLogExample);
        transLogList.forEach(this::newPipelineTask);
    }

    @Override
    public Integer limit() {
        return 500;
    }

    private TransLogExample createTransLogExample(Date date) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andTransTypeEqualTo("REPAY")
                .andResultEqualTo("FAILED")
                .andCreatedAtBetween(new DateTime(date).withTimeAtStartOfDay().toDate(),
                        new DateTime(date).plusDays(1).withTimeAtStartOfDay().toDate());
        return transLogExample;
    }

    private void newPipelineTask(TransLog transLog) {
        String bank = BankEnum.SRCBANK.toString();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrder.getStageOrderNo(), transLog.getEndStage());
        List<Integer> stageNoList = new ArrayList<>();
        String reyType = "02";
        if (transLog.getEndStage().equals(stageOrder.getTotalStage()) && stagePlan.getRepayDate().after(new Date())) {
            reyType = "01";
        } else {
            stageNoList.add(transLog.getBeginStage());
        }
        String bizSerial = UUID.randomUUID().toString();
        String repayApplyNo = sequenceUtil.getSeqNo(bank, BizSupportEnum.REPAY);
        JSONObject dataJson = new JSONObject();
        dataJson.put("transSerial", stageOrder.getTransSerial());
        dataJson.put("reyType", reyType);

        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder()
                .bizSerial(transLog.getBizSerial()).bank(bank)
                .assetId(stageOrder.getAssetId())
                .repayReq(RepayReq.builder().orderNo(stageOrder.getStageOrderNo()).uid(stageOrder.getUid()).bizSerial(bizSerial).stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder()
                        .stageOrderNo(stageOrder.getStageOrderNo())
                        .totalStage(stageOrder.getTotalStage())
                        .stage(transLog.getBeginStage())
                        .build()))
                        .build())
                .dataJson(dataJson)
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .repayApplyNo(repayApplyNo)
                .stageNoList(stageNoList)
                .repayTrialResp(RepayTrialResp.builder().trialAmount(new BigDecimal(0)).build())
                .build();
        bizFlowFactory.createBizFlow("fundcore_srcb_reppeat_repay", bizSerial, Maps.newHashMap(), bo);
    }
}
