package cn.caijiajia.fundcore.service.fundcore.batch.xwyh;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.CardBindStatus;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.repair.RepairOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.xwyh.XwyhRepaySuccessService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Created by zhanghao on 2019/8/20.
 */
@Slf4j
@Service
public class XwyhSyncRepayService extends LimitQueryService {
    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ValidationLogService validationLogService;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private XwyhRepaySuccessService xwyhRepaySuccessService;

    @Autowired
    private Configs configs;

    @Autowired
    private RepairOrderService repairOrderService;

    @Override
    public Integer getCount(Date date) {
        return stagePlanService.countSyncFundPlan(date);
    }

    public void execute(Date date) {
        execute0(date);
        // 处理提前结清，没有同步给资方的订单
        handleSettleUp();
    }

    public void handleSettleUp() {
        List<StageOrder> stageOrders = stageOrderService.getOrdersByHbAndFundStatus(StageOrderStatus.PAY_OFF.toString(), StageOrderStatus.LENDING.toString());
        if (CollectionUtils.isNotEmpty(stageOrders)) {
            stageOrders.stream().forEach(stageOrder -> {
                StagePlan stagePlan = stagePlanService.getStagePlan(stageOrder.getStageOrderNo(), stageOrder.getTotalStage());
                if (new DateTime(stagePlan.getRepayDate()).isAfterNow()) {
                    Map<String, Integer> resultMap = Maps.newConcurrentMap();
                    resultMap.put("SYNC_REPAY", 1);
                    resultMap.put("PAYMENT", 1);
                    resultMap.putIfAbsent(RepayCheckEnum.SETTLE_ADVANCE.toString(), 1);
                    String bizSerial = UUID.randomUUID().toString();
                    xwyhRepaySuccessService.createRepayBizFlowTask(buildRepaySuccessInfo(stageOrder), stagePlan, resultMap, bizSerial);
                }
            });
        }
    }

    public RepaySuccessInfo buildRepaySuccessInfo(StageOrder stageOrder) {
        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setUid(stageOrder.getUid());
        repaySuccessInfo.setBank(BankEnum.valueOf(DbKeyThreadlocalStore.getBankThreadLocal()));
        repaySuccessInfo.setOrderNo(stageOrder.getStageOrderNo());
        repaySuccessInfo.setStageList(Lists.newArrayList(stageOrder.getTotalStage()));
        return repaySuccessInfo;
    }

    @Override
    public void handle(Date date, Integer begin, Integer limitQuery) {
        List<StagePlan> stagePlans = stagePlanService.getSyncFundPlanByLimit(date, begin, limitQuery);
        stagePlans.stream().forEach(stagePlan -> newPipelineTask(stagePlan));
    }

    public void newPipelineTask(StagePlan stagePlan) {
        // 逾期28内均可以推送还款信息流
        final boolean inGraceDay = new DateTime(stagePlan.getRepayDate()).plusDays(28).isAfterNow() && DateTimeComparator.getInstance().compare(stagePlan.getRepayDate(), new Date()) < 0;
        if (inGraceDay) {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
            String bizSerial = UUID.randomUUID().toString();
            createRepayBizFlowTask(stagePlan, bizSerial, stageOrder.getUid());
        }
    }

    private void createRepayBizFlowTask(StagePlan stagePlan, String bizSerial, String uid) {
        String bsKey = configs.getOfflineRepayBizkey().get(BankEnum.XWYH.toString());
        Map<String, Object> facts = Maps.newHashMap();
        List<RepayReq.StagePlanBo> stagePlans = new ArrayList<>();
        RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder()
                .stageOrderNo(stagePlan.getStageOrderNo())
                .stage(stagePlan.getStageNo())
                .totalStage(stagePlan.getTotalStage())
                .build();
        stagePlans.add(stagePlanBo);
        ValidationLog validationLog = validationLogService.getValidationLog(uid, CardBindStatus.SUCCESS);
        if (validationLog == null) {
            log.warn("uid={},没有绑卡信息，找不到userId", uid);
            return ;
        }
        JSONObject dataJson = new JSONObject();
        dataJson.put("validationLog", validationLog);
        dataJson.put("userId", validationLog.getMessage());
        dataJson.put("originOrderNo", repairOrderService.getOriginOrderNo(stagePlan.getStageOrderNo()));
        Map<String, Integer> resultMap = Maps.newHashMap();
        resultMap.put("SYNC_REPAY", 1);
        resultMap.put("PAYMENT", 1);
        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder()
                .bizSupport(BizSupportEnum.REPAY)
                .assetId(stagePlan.getAssetId())
                .bizSerial(bizSerial)
                .bank(BankEnum.XWYH.toString())
                .repayReq(RepayReq.builder()
                        .orderNo(stagePlan.getStageOrderNo())
                        .uid(uid).stagePlans(stagePlans)
                        .bizSerial(bizSerial).build())
                .dataJson(dataJson)
                .loanNo(stagePlan.getStageOrderNo())
                .resultMap(resultMap)
                .build();
        bizFlowFactory.createBizFlow(bsKey, bizSerial, facts, bo);
    }

    @Override
    public Integer limit() {
        return 500;
    }
}
