package cn.caijiajia.fundcore.service.fundcore.batch.srcb;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class SrcbMissPushRepayService extends LimitQueryService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private SequenceUtil sequenceUtil;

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
                .andResultEqualTo("UNKNOWN")
                .andBeginStageEqualTo(2);
        return transLogExample;
    }

    private TransLogExample createTransLogExample(TransLog transLog) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andTransTypeEqualTo("REPAY")
                .andStageOrderNoEqualTo(transLog.getStageOrderNo())
                .andBeginStageLessThan(transLog.getBeginStage());
        return transLogExample;
    }

    private void newPipelineTask(TransLog transLog) {
        if (transLogMapper.countByExample(createTransLogExample(transLog)) > 0) {
            log.info("未漏推:" + transLog.getStageOrderNo() + "|期数：" + transLog.getBeginStage());
            return;
        }
        String bank = BankEnum.SRCBANK.toString();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());
        List<Integer> stageNoList = new ArrayList<>();
        stageNoList.add(1);
        String bizSerial = UUID.randomUUID().toString();
        String repayApplyNo = sequenceUtil.getSeqNo(bank, BizSupportEnum.REPAY);
        JSONObject dataJson = new JSONObject();
        dataJson.put("transSerial", stageOrder.getTransSerial());
        dataJson.put("reyType", "02");
        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder()
                .bizSerial(bizSerial).bank(bank)
                .assetId(stageOrder.getAssetId())
                .repayReq(RepayReq.builder().orderNo(stageOrder.getStageOrderNo()).uid(stageOrder.getUid()).bizSerial(bizSerial).stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder()
                        .stageOrderNo(stageOrder.getStageOrderNo())
                        .totalStage(stageOrder.getTotalStage())
                        .stage(1)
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
        createRepayTransLog(bo, stageOrder);
        bizFlowFactory.createBizFlow("fundcore_srcb_reppeat_repay", bizSerial, Maps.newHashMap(), bo);
    }

    private void createRepayTransLog(RepayTransBo repayTransBo, StageOrder stageOrder) {
        TransLog settleLog = new TransLog();
        settleLog.setTransSerial(UUID.randomUUID().toString());
        settleLog.setBizSerial(repayTransBo.getBizSerial());
        settleLog.setUid(stageOrder.getUid());
        settleLog.setStageOrderNo(stageOrder.getStageOrderNo());
        settleLog.setBeginStage(1);
        settleLog.setEndStage(1);
        settleLog.setTransType(TranType.REPAY.toString());
        settleLog.setSubTransType(repayTransBo.getBank() + "_" + TranType.REPAY.toString());
        settleLog.setResult(TransResultStatus.UNKNOWN.toString());
        settleLog.setBank(repayTransBo.getBank());
        settleLog.setDeductChannel(RepayChannelEnum.PAYMENT.toString());
        log.info("上海农商银行漏推transLog:{}", JSONObject.toJSONString(settleLog));
        this.transLogMapper.insertSelective(settleLog);
    }
}
