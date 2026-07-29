package cn.caijiajia.fundcore.service.fundcore.batch.snbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class SnBankPushCompService extends LimitQueryService {

    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private FundConfigService fundConfigService;


    private static final String INCOME_NOTIFY_TEMPLATE = "%s.REPAY.INCOME.NOTIFY";

    private static final String SNBANK_ASSET_ID = "SNBANK_ZSPH";

    @Autowired
    private BankBizDecisionService bankBizDecisionService;

    @Override
    public Integer getCount(Date date) {
        return stagePlanMapper.countByExample(createStagePlanExample(date));
    }

    public void execute(Date date) {
        execute0(date);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = createStagePlanExample(date);
        stagePlanExample.setOrderByClause("id limit " + begin + "," + limit);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        stagePlans.forEach(stagePlan -> {
            newPipelineTask(stagePlan);
        });
    }

    @Override
    public Integer limit() {
        return 500;
    }

    private StagePlanExample createStagePlanExample(Date date) {
        // 获取切扣天数
        int gracePeriod = Optional.ofNullable(fundConfigService.getGracePeriod(BankEnum.SNBANK.name(), SNBANK_ASSET_ID))
                .orElse(0);
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andRepayDateLessThanOrEqualTo(new DateTime(date).minusDays(gracePeriod).withTimeAtStartOfDay().toDate())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }

    private void newPipelineTask(StagePlan stagePlan) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(stagePlan.getStageOrderNo())
                .andSubTransTypeIn(Lists.newArrayList(getBank() + "_" + "MARGIN"))
                .andBeginStageEqualTo(stagePlan.getStageNo());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isNotEmpty(transLogs)) {
            //去除已经发起代偿的
            return;
        }
        String bizSerial = UUID.randomUUID().toString();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());

        RepayReq repayReq = RepayReq.builder()
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .bank(getBank())
                .bizSerial(bizSerial)
                .stagePlans(buildStagePlans(stageOrder, stagePlan))
                .repayTotal(stagePlan.getTotalAmount())
                .uid(stageOrder.getUid())
                .build();

        RepayTransBo bo = RepayTransBo.builder()
                .bizSupport(BizSupportEnum.REPAY)
                .bank(BankEnum.SNBANK.name())
                .assetId(stageOrder.getAssetId())
                .bizSerial(bizSerial)
                .repayReq(repayReq)
                .dataJson(new JSONObject())
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .isMargin(Boolean.TRUE)
                .settle(Boolean.FALSE)
                .stageNoList(Lists.newArrayList(stagePlan.getStageNo()))
                .repayDate(new Date())
                .build();
        createMarginRepayTransLog(repayReq, bo);

        log.info("创建同步还款业务流{}", JSONObject.toJSONString(bo));
        String bsKey = repayConfigs.getRepayBizkey().get(String.format(INCOME_NOTIFY_TEMPLATE, bo.getBank()));
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(bo.getBank());
        bizFlowFactory.createBizFlow(bsKey, bizSerial, facts, bo);
    }

    private List<RepayReq.StagePlanBo> buildStagePlans(StageOrder stageOrder, StagePlan stagePlan) {
        List<RepayReq.StagePlanBo> stagePlans = Lists.newArrayList();
        stagePlans.add(RepayReq.StagePlanBo.builder()
                .stageOrderNo(stageOrder.getStageOrderNo())
                .stage(stagePlan.getStageNo()) //期次数
                .totalStage(stageOrder.getTotalStage()) //总期数
                .principal(stagePlan.getPrincipal())//本金
                .interest(stagePlan.getInterest()) //利息
                .totalAmount(stagePlan.getTotalAmount()) //应还总金额
                .build());
        return stagePlans;
    }

    public void createMarginRepayTransLog(RepayReq repayReq, RepayTransBo repayTransBo) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(repayReq.getBizSerial());
        transLog.setUid(repayReq.getUid());
        transLog.setBeginStage(repayReq.getStagePlans().get(0).getStage());
        transLog.setEndStage(repayReq.getStagePlans().get(repayReq.getStagePlans().size() - 1).getStage());
        transLog.setStageOrderNo(repayReq.getStagePlans().get(0).getStageOrderNo());
        transLog.setTransType(TransType.INCOME.toString());
        transLog.setSubTransType(getBank() + "_" + "MARGIN");
        transLog.setResult(TransResultStatus.UNKNOWN.toString());
        transLog.setBank(repayReq.getBank());
        transLog.setCardNo(repayReq.getCardNo());
        this.transLogMapper.insertSelective(transLog);
    }

    protected String getBank() {
        return BankEnum.SNBANK.toString();
    }
}
