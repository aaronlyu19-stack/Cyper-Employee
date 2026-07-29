package cn.caijiajia.fundcore.service.fundcore.batch.xmgj;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xmgj.XmgjCompensatoryReconService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class XmgjBankPushCompService extends LimitQueryService {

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
    private XmgjCompensatoryReconService xmgjCompensatoryReconService;
    @Resource
    private Configs configs;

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
        log.info("XmgjBankPushCompService厦门国际代偿stagePlan={}",JSONObject.toJSONString(stagePlanExample));
        stagePlans.forEach(stagePlan -> {
            newPipelineTask(stagePlan);
        });
    }

    @Override
    public Integer limit() {
        return 1000;
    }

    private StagePlanExample createStagePlanExample(Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        if(getBuyBackParam().isEmpty()){
            stagePlanExample.createCriteria()
                    .andRepayDateLessThanOrEqualTo(new DateTime(date).minusDays(getFreeFeeDays()).withTimeAtStartOfDay().toDate())
                    .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        }else{
            Date buyBackCutDate = DateUtils.stringToDate(getBuyBackParam().get("buyBackCutDate").toString(), DateStyle.YYYY_MM_DD);//代偿or回购切换日
            stagePlanExample.createCriteria()
                    .andRepayDateLessThanOrEqualTo(new DateTime(date).minusDays(getFreeFeeDays()).withTimeAtStartOfDay().toDate())
                    .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                    .andCreatedAtLessThan(buyBackCutDate);
        }
        return stagePlanExample;
    }

    protected Integer getFreeFeeDays() {
        return 3;
    }

    private Map<String,Object> getBuyBackParam() {
        Map<String, Object> bankMap = configs.getBankProperties().get(getBank());
        if(bankMap != null && bankMap.containsKey("buyBackDay") && bankMap.containsKey("buyBackCutDate")){
            return bankMap;
        }
        return new HashMap<>();
    }

    private void newPipelineTask(StagePlan stagePlan) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(stagePlan.getStageOrderNo())
                .andSubTransTypeIn(Lists.newArrayList(getBank() + "_" + "MARGIN"))
                .andBeginStageEqualTo(stagePlan.getStageNo());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isNotEmpty(transLogs)) {
            log.info("XmgjBankPushCompService厦门国际代偿剔除stagePlan={}",JSONObject.toJSONString(transLogs));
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
                .stagePlans(buildStagePlans(stageOrder,stagePlan))
                .uid(stageOrder.getUid())
                .build();

        RepayTransBo bo = RepayTransBo.builder()
                .bizSupport(BizSupportEnum.REPAY)
                .bank(BankEnum.XMGJBANK.name())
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
        createMarginRepayTransLog(repayReq,bo);

        log.info("创建同步还款业务流{}", JSONObject.toJSONString(bo));
        String bsKey = "fundcore_xmgj_margin";
        bizFlowFactory.runBizFlow(getBank(),bsKey, bizSerial, new HashMap<>(), bo);
    }

    private List<RepayReq.StagePlanBo> buildStagePlans(StageOrder stageOrder,StagePlan stagePlan) {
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

    public void createMarginRepayTransLog(RepayReq repayReq,RepayTransBo repayTransBo) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(repayReq.getBizSerial());
        transLog.setUid(repayReq.getUid());
        transLog.setBeginStage(repayReq.getStagePlans().get(0).getStage());
        transLog.setEndStage(repayReq.getStagePlans().get(repayReq.getStagePlans().size() - 1).getStage());
        transLog.setStageOrderNo(repayReq.getStagePlans().get(0).getStageOrderNo());
        transLog.setTransType(TranType.REPAY.toString());
        transLog.setSubTransType(getBank() + "_" + "MARGIN");
        transLog.setResult(TransResultStatus.UNKNOWN.toString());
        transLog.setBank(repayReq.getBank());
        transLog.setCardNo(repayReq.getCardNo());
        this.transLogMapper.insertSelective(transLog);
    }

    protected String getBank() {
        return BankEnum.XMGJBANK.toString();
    }
}
