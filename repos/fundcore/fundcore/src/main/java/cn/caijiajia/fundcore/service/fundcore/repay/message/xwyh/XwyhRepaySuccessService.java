package cn.caijiajia.fundcore.service.fundcore.repay.message.xwyh;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.CardBindStatus;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.repair.RepairOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractRepaySuccessService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@SupportBank(BankEnum.XWYH)
public class XwyhRepaySuccessService extends AbstractRepaySuccessService {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private ValidationLogService validationLogService;

    @Autowired
    private Configs configs;

    @Autowired
    private RepairOrderService repairOrderService;


    @Override
    protected void doAfterStagePlanPayOff(RepaySuccessInfo repaySuccessInfo) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repaySuccessInfo.getOrderNo(), repaySuccessInfo.getStageList());
        // 还款信息是一期一期入账的，这里直接获取第一期即可
        StagePlan stagePlan = stagePlans.get(0);
        Map<String, Integer> resultMap = Maps.newConcurrentMap();
        // 如果资方是LENDING,说明是Payment扣款，需要同步还款信息给新网银行
        if (StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())) {
            resultMap.put("SYNC_REPAY", 1);
            resultMap.put("PAYMENT", 1);
            // 逾期28天都可以推送给新网扣款
            Boolean inGraceDay = new DateTime(stagePlan.getRepayDate()).plusDays(28).isAfterNow() && DateTimeComparator.getInstance().compare(stagePlan.getRepayDate(), new Date()) < 0;
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
            String bizSerial;
            // 如果还呗结清，并且当前时间小于最后一期还款日，则认定为是提前结清
            if (StageOrderStatus.PAY_OFF.toString().equals(stageOrder.getHbStatus()) && new DateTime(stagePlan.getRepayDate()).isAfterNow() && stagePlan.getStageNo().compareTo(stagePlan.getTotalStage()) == 0) {
                resultMap.putIfAbsent(RepayCheckEnum.SETTLE_ADVANCE.toString(), 1);
                bizSerial = UUID.randomUUID().toString();
                createRepayBizFlowTask(repaySuccessInfo, stagePlan, resultMap, bizSerial);
            } else {
                // 判断前一期是否已还, 如果前面一期已还并且当前处于宽限期内
                StagePlan lastStagePlan = stagePlanService.getLastStagePlan(stagePlan);
                Boolean lastPayOff = Optional.ofNullable(lastStagePlan).map(plan -> StagePlanStatusEnum.PAY_OFF.toString().equals(plan.getFundStatus())).orElse(true);
                if (lastPayOff && inGraceDay) {
                    bizSerial = UUID.randomUUID().toString();
                    createRepayBizFlowTask(repaySuccessInfo, stagePlan, resultMap, bizSerial);
                }
            }
        }
    }

    public void createRepayBizFlowTask(RepaySuccessInfo repayInfo, StagePlan stagePlan, Map<String, Integer> resultMap, String bizSerial) {
        String bank = repayInfo.getBank().name();
        String bsKey = configs.getOfflineRepayBizkey().get(bank);
        Map<String, Object> facts = Maps.newHashMap();
        List<RepayReq.StagePlanBo> stagePlans = new ArrayList<>();
        RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder()
                .stageOrderNo(repayInfo.getOrderNo())
                .stage(resultMap.containsKey(RepayCheckEnum.SETTLE_ADVANCE.toString()) ? stagePlan.getTotalStage() : stagePlan.getStageNo())
                .totalStage(stagePlan.getTotalStage())
                .build();
        stagePlans.add(stagePlanBo);
        ValidationLog validationLog = validationLogService.getValidationLog(repayInfo.getUid(), CardBindStatus.SUCCESS);
        if (validationLog == null) {
            log.warn("uid={},没有绑卡信息，找不到userId", repayInfo.getUid());
            return;
        }
        JSONObject dataJson = new JSONObject();
        dataJson.put("validationLog", validationLog);
        dataJson.put("userId", validationLog.getMessage());
        dataJson.put("originOrderNo", repairOrderService.getOriginOrderNo(repayInfo.getOrderNo()));
        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder().bizSupport(BizSupportEnum.REPAY).assetId(stagePlan.getAssetId()).bizSerial(bizSerial).bank(bank).repayReq(RepayReq.builder().orderNo(repayInfo.getOrderNo()).uid(repayInfo.getUid()).stagePlans(stagePlans).bizSerial(bizSerial).build()).dataJson(dataJson).loanNo(stagePlan.getStageOrderNo()).resultMap(resultMap).build();
        bizFlowFactory.createBizFlow(bsKey, bizSerial, facts, bo);
    }
}
