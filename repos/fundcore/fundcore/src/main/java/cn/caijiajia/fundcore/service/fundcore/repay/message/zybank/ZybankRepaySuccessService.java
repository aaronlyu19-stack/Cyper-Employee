package cn.caijiajia.fundcore.service.fundcore.repay.message.zybank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractRepaySuccessService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@SupportBank(BankEnum.ZYBANK)
public class ZybankRepaySuccessService  extends AbstractRepaySuccessService {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private BankBizDecisionService bankBizDecisionService;
    /**
     * 复写还款计划
     *
     * @param repaySuccessInfo
     */
    @Override
    protected void doAfterStagePlanPayOff(RepaySuccessInfo repaySuccessInfo) {
        log.info("中原银行还款消息参数:{}", JSONObject.toJSONString(repaySuccessInfo));
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repaySuccessInfo.getOrderNo(), repaySuccessInfo.getStageList());
        String bizSerial = UUID.randomUUID().toString();
        createRepayBizFlowTask(repaySuccessInfo, stagePlans, bizSerial, null, false);
    }

    public void newPipelineTask(StagePlan stagePlan,Boolean isMargin) {
        StageOrder stageOrder=stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        String bank = BankEnum.ZYBANK.name();
        String bizSerial = UUID.randomUUID().toString();
        String bsKey = repayConfigs.getRepayBizkey().get(bank);
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(bank);
        List<RepayReq.StagePlanBo> stagePlans = new ArrayList<>();
        RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder()
                .stageOrderNo(stagePlan.getStageOrderNo())
                .totalStage(stageOrder.getTotalStage())
                .stage(stagePlan.getStageNo())
                .build();
        stagePlans.add(stagePlanBo);
        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder()
                .bizSupport(BizSupportEnum.REPAY)
                .assetId(stagePlan.getAssetId())
                .bizSerial(bizSerial).bank(bank)
                .repayReq(RepayReq.builder().orderNo(stagePlan.getStageOrderNo()).uid(stageOrder.getUid())
                        .stagePlans(stagePlans).bizSerial(bizSerial).cardNo(stageOrder.getLendCardNo()).build())
                .dataJson(new JSONObject())
                .stageNoList(stagePlans.stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList()))
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .settle(false)
                .repayDate(new Date())
                .amount(stagePlan.getTotalAmount())
                .resultMap(null)
                .isMargin(isMargin)
                .build();
        log.info("创建同步还款业务流{}", JSONObject.toJSONString(bo));
        bizFlowFactory.createBizFlow(bsKey, bizSerial, facts, bo);
    }
}
