package cn.caijiajia.fundcore.job.buyback.xmgjbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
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
public class XmgjBankPushBuyBackService extends LimitQueryService {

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
    @Resource
    private Configs configs;

    public void execute(Date date) {
        execute0(date);
    }

    @Override
    public Integer getCount(Date date) {
        StagePlanExample stagePlanExample = createStagePlanExample(date);
        if(stagePlanExample != null){
            return stagePlanMapper.countByExample(stagePlanExample);
        }
        return 0;
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = createStagePlanExample(date);
        if(stagePlanExample != null){
            stagePlanExample.setOrderByClause("id limit " + begin + "," + limit);
            List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
            log.info("XmgjBankPushCompService厦门国际回购stagePlan={}", JSONObject.toJSONString(stagePlanExample));
            stagePlans.forEach(stagePlan -> {
                newPipelineTask(stagePlan);
            });
        }
    }

    private void newPipelineTask(StagePlan stagePlan) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(stagePlan.getStageOrderNo())
                .andSubTransTypeIn(Lists.newArrayList(getBank() + "_" + "MARGIN"))
                .andBeginStageEqualTo(stagePlan.getStageNo());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isNotEmpty(transLogs)) {
            log.info("XmgjBankPushCompService厦门国际回购剔除stagePlan={}",JSONObject.toJSONString(transLogs));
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
        JSONObject dataJson = new JSONObject();
        dataJson.put("fundPreStatus", BuybackTagEnum.BUYBACK.name());

        RepayTransBo bo = RepayTransBo.builder()
                .bizSupport(BizSupportEnum.REPAY)
                .bank(BankEnum.XMGJBANK.name())
                .bizSerial(bizSerial)
                .repayReq(repayReq)
                .dataJson(dataJson)
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .isMargin(Boolean.TRUE)
                .settle(Boolean.FALSE)
                .stageNoList(repayReq.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList()))
                .repayDate(new Date())
                .build();
        createMarginRepayTransLog(repayReq,bo);

        log.info("创建同步还款业务流{}", JSONObject.toJSONString(bo));
        String bsKey = "fundcore_xmgj_margin";
        bizFlowFactory.runBizFlow(getBank(),bsKey, bizSerial, new HashMap<>(), bo);
    }

    public Map<String,Object> getBuyBackParam() {
        Map<String, Object> bankMap = configs.getBankProperties().get(getBank());
        if(bankMap != null && bankMap.containsKey("buyBackDay") && bankMap.containsKey("buyBackCutDate")){
            return bankMap;
        }
        return new HashMap<>();
    }

    private List<RepayReq.StagePlanBo> buildStagePlans(StageOrder stageOrder,StagePlan stagePlan) {
        List<RepayReq.StagePlanBo> stagePlans = Lists.newArrayList();
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
                .andStageNoGreaterThanOrEqualTo(stagePlan.getStageNo()).andStageNoLessThanOrEqualTo(stagePlan.getTotalStage())
                .andFundEqualTo(stageOrder.getFund());

        List<StagePlan> stagePlanBuyBacks = stagePlanMapper.selectByExample(stagePlanExample);
        stagePlanBuyBacks.forEach(stagePlanBuyBack -> {
            stagePlans.add(RepayReq.StagePlanBo.builder()
                    .stageOrderNo(stageOrder.getStageOrderNo())
                    .stage(stagePlanBuyBack.getStageNo()) //期次数
                    .totalStage(stageOrder.getTotalStage()) //总期数
                    .principal(stagePlanBuyBack.getPrincipal())//本金
                    .interest(stagePlanBuyBack.getInterest()) //利息
                    .totalAmount(stagePlanBuyBack.getTotalAmount()) //应还总金额
                    .build());
        });
        return stagePlans;
    }

    public void createMarginRepayTransLog(RepayReq repayReq,RepayTransBo repayTransBo) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(repayReq.getBizSerial());
        transLog.setUid(repayReq.getUid());
        transLog.setBeginStage(repayReq.getStagePlans().get(0).getStage());
        transLog.setEndStage(repayReq.getStagePlans().get(0).getTotalStage());
        transLog.setStageOrderNo(repayReq.getStagePlans().get(0).getStageOrderNo());
        transLog.setTransType(TranType.REPAY.toString());
        transLog.setSubTransType(getBank() + "_" + "MARGIN");
        transLog.setResult(TransResultStatus.UNKNOWN.toString());
        transLog.setBank(repayReq.getBank());
        transLog.setCardNo(repayReq.getCardNo());
        this.transLogMapper.insertSelective(transLog);
    }

    private StagePlanExample createStagePlanExample(Date date) {
        if(!getBuyBackParam().isEmpty()){
            StagePlanExample stagePlanExample = new StagePlanExample();
            Integer buyBackDay = Integer.parseInt(getBuyBackParam().get("buyBackDay").toString());//回购天数
            Date buyBackCutDate = DateUtils.stringToDate(getBuyBackParam().get("buyBackCutDate").toString(),DateStyle.YYYY_MM_DD);//代偿or回购切换日
            stagePlanExample.createCriteria()
                    .andRepayDateLessThanOrEqualTo(new DateTime(date).minusDays(buyBackDay).withTimeAtStartOfDay().toDate())
                    .andCreatedAtGreaterThanOrEqualTo(buyBackCutDate)
                    .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            return stagePlanExample;
        }
        return null;
    }

    @Override
    public Integer limit() {
        return 1000;
    }

    protected String getBank() {
        return BankEnum.XMGJBANK.toString();
    }
}