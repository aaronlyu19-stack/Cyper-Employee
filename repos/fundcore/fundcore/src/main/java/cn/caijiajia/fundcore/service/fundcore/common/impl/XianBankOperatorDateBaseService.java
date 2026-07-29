package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Created by huangshimin on 2020-09-16.
 */
@Slf4j
@Service
public class XianBankOperatorDateBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Override
    public void doAfterSplitAmount(RepayResult repayResult, List<Integer> stageNos) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayResult.getOrderNo(), stageNos);
        stagePlans.sort(Comparator.comparingInt(StagePlan::getStageNo));
        // 宽限期
        Integer compensateDay = configs.getFundcoreRepayGracePeriod().get(repayResult.getBank());

        // 防止有宽限期之后或者已经代偿的进来
        Iterator<StagePlan> iterator = stagePlans.iterator();
        while (iterator.hasNext()) {
            StagePlan plan = iterator.next();
            // 还款日
            Date repayDate = plan.getRepayDate();
            // 实际还款日
            Date realRepayTime = Optional.ofNullable(repayResult.getRepayTime()).orElse(new Date());
            // 宽限期最后一天
            Date compensateWithOut = new DateTime(repayDate).plusDays(compensateDay).toDate();
            // 首先将宽限期外还款的给拦住， 用户还款日期在宽限期之后
            if (DateUtils.compareDate(compensateWithOut, realRepayTime) < 0 || (plan.getIsMargin() != null && plan.getIsMargin())) {
                iterator.remove();
            }
        }

        if (CollectionUtils.isNotEmpty(stagePlans)) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayResult.getOrderNo());
            createRepayTransLog(stagePlans, order, stageNos);
        }
    }

    //创建transLog
    private void createRepayTransLog(List<StagePlan> stagePlans, StageOrder order, List<Integer> integerList) {
        StagePlan stagePlan = stagePlans.get(stagePlans.size() - 1);
        String bizSerial = stagePlan.getStagePlanNo() + "_repay";
        TransLog repayLog = new TransLog();
        repayLog.setTransSerial(UUID.randomUUID().toString());
        repayLog.setBizSerial(bizSerial);
        repayLog.setUid(order.getUid());
        repayLog.setStageOrderNo(order.getStageOrderNo());
        repayLog.setBeginStage(Collections.min(integerList));
        repayLog.setEndStage(Collections.max(integerList));
        repayLog.setTransType(TranType.REPAY.toString());
        repayLog.setSubTransType(order.getFund() + "_" + TranType.REPAY.toString());
        repayLog.setResult(TransResultStatus.UNKNOWN.toString());
        repayLog.setBank(order.getFund());
        this.transLogService.insertSelective(repayLog);
        createBizFlow(bizSerial, order, stagePlans, integerList);
    }

    private void createBizFlow(String bizSerial, StageOrder order, List<StagePlan> stagePlanList, List<Integer> integerList) {
        String bsKey = repayConfigs.getRepayBizkey().get(order.getFund());

        List<RepayReq.StagePlanBo> stagePlans = new ArrayList<>();
        for (StagePlan plan : stagePlanList) {
            RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder()
                    .stageOrderNo(order.getStageOrderNo())
                    .totalStage(order.getTotalStage())
                    .stage(plan.getStageNo())
                    .build();
            stagePlans.add(stagePlanBo);
        }

        Integer repayTotal = stagePlanList.stream().mapToInt(StagePlan::getTotalAmount).sum();

        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder().assetId(order.getAssetId())
                .bizSerial(bizSerial).bank(order.getFund()).bizSupport(BizSupportEnum.REPAY)
                .repayReq(RepayReq.builder().orderNo(order.getStageOrderNo()).uid(order.getUid()).bizSerial(bizSerial).repayTotal(repayTotal).stagePlans(stagePlans).build())
                .dataJson(new JSONObject())
                .stageNoList(integerList)
                .loanNo(order.getLoanReceiptNo())
                .uid(order.getUid())
                .orderNo(order.getStageOrderNo())
                .settle(StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus()))
                .build();

        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial);
        if (bfFlowInfoMapper.countByExample(bfFlowInfoExample) == 0) {
            bizFlowFactory.createBizFlow(bsKey, bizSerial, Maps.newHashMap(), bo);
        }
    }

    @Override
    public String getBank() {
        return BankEnum.XIANBANK.name();
    }

}
