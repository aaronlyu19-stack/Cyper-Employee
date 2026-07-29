package cn.caijiajia.fundcore.service.fundcore.batch.snbank;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.configuration.SnbankConfigs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Slf4j
@Service
public class SnBankDataRepairService extends LimitQueryService {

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
    @Autowired
    private SnbankConfigs snbankConfigs;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private CreditInfoService creditInfoService;


    private static final String INCOME_NOTIFY_TEMPLATE = "%s.REPAY.INCOME.NOTIFY";

    private static final String SNBANK_ASSET_ID = "SNBANK_ZSPH";

    @Autowired
    private BankBizDecisionService bankBizDecisionService;

    @Override
    public Integer getCount(Date date) {
        return snbankConfigs.getSnbankStagePlanIds().size();
    }

    public void execute(Date date) {
        execute0(date);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        List<Integer> stagePlanIds = snbankConfigs.getSnbankStagePlanIds();
        if (CollectionUtils.isEmpty(stagePlanIds)) {
            return;
        }
        stagePlanIds.forEach(stagePlanId -> {
            StagePlan stagePlan = stagePlanMapper.selectByPrimaryKey(stagePlanId);
            newPipelineTask(stagePlan);
        });
    }

    @Override
    public Integer limit() {
        return 2000;
    }

    private void newPipelineTask(StagePlan stagePlan) {
        String bizSerial = UUID.randomUUID().toString();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());

        RepayReq repayReq = RepayReq.builder()
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .bank(getBank())
                .bizSerial(bizSerial)
                .stagePlans(buildStagePlans(stageOrder, stagePlan))
                .repayTotal(0)
                .uid(stageOrder.getUid())
                .build();

        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        JSONObject data = new JSONObject();
        Map<String, Integer> resultMap = new HashMap<>(1);
        Map<String, Object> creditInfoMap = new HashMap<>(1);
        creditInfoMap.put("certNo", creditInfo.getCertNo());
        data.put("creditInfo", creditInfoMap);

        String repayNo = sequenceUtil.getSeqNo(BankEnum.SNBANK.name(), BizSupportEnum.REPAY);

        RepayTransBo bo = RepayTransBo.builder()
                .bizSupport(BizSupportEnum.REPAY)
                .bank(BankEnum.SNBANK.name())
                .assetId(stageOrder.getAssetId())
                .bizSerial(bizSerial)
                .repayReq(repayReq)
                .dataJson(data)
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .isMargin(Boolean.TRUE)
                .settle(Boolean.FALSE)
                .stageNoList(Lists.newArrayList(stagePlan.getStageNo()))
                .repayDate(new Date())
                .repayApplyNo(repayNo)
                .resultMap(resultMap)
                .build();
        createMarginRepayTransLog(repayReq, bo);

        log.info("苏宁银行修数创建同步还款业务流{}", JSONObject.toJSONString(bo));
        String bsKey = "snbank_repay_repair_process";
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
        transLog.setTransType(TransType.REPAY.toString());
        transLog.setSubTransType(getBank() + "_" + "REPAIR");
        transLog.setResult(TransResultStatus.UNKNOWN.toString());
        transLog.setBank(repayReq.getBank());
        transLog.setCardNo(repayReq.getCardNo());
        this.transLogMapper.insertSelective(transLog);
    }

    protected String getBank() {
        return BankEnum.SNBANK.toString();
    }
}
