package cn.sunline.service.repay;

import cn.caijiajia.feecalculator.common.bo.IncomeOrderBo;
import cn.caijiajia.feecalculator.common.bo.IncomePlanBo;
//import cn.caijiajia.feecalculator.common.bo.ReserveNegotiatePlanBo;
import cn.caijiajia.feecalculator.common.req.repay.RepayReserveReq;
import cn.caijiajia.feecalculator.common.resp.repay.RepayAmountInfoBo;
import cn.caijiajia.feecalculator.common.resp.repay.RepayReserveResp;
import cn.caijiajia.feecalculator.rpc.feign.RepayTrialFeignClientV2;
import cn.sunline.BaseTest;
import cn.sunline.cls.base.facility.trial.AdjustAmountInfoBo;
import cn.sunline.cls.base.facility.trial.IncomeNegotiatePlanRevokeTrial;
import cn.sunline.cls.base.facility.trial.IncomeOrderRevokeTrial;
import cn.sunline.cls.base.facility.trial.IncomePlanRevokeTrial;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanOrderItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderResp;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeNegotiatePlanTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeOrderTrial;
import cn.sunline.cls.own.service.api.tfc.revoke.proto.TFCRepayRevokeReq;
import cn.sunline.cls.own.service.api.tfc.revoke.proto.TFCRepayRevokeResp;
import cn.sunline.cls.param.enums.DeductType;
import cn.sunline.feignclient.model.tfc.IncomeNegotiatePlanTrialFeign;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.service.maintest.repay.RepayService;
import cn.sunline.service.maintest.withdraw.WithDrawService;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还款冲销测试类
 * </pre>
 * Created by wangtaotao on 2022/6/21.
 */
@Ignore
public class RepayRevokeTest extends BaseTest {

    @Autowired
    private RepayTrialFeignClientV2 repayTrialFeignClientV2;
    @Autowired
    @Qualifier("tnqOrder")
    private CommonProcessor tnqOrder;
    @Autowired
    @Qualifier("tfcRepayRevoke")
    private CommonProcessor tfcRepayRevoke;

    @Autowired
    private WithDrawService withDrawService;
    @Autowired
    private RepayService repayService;

    @Value("classpath:withdraw/订单制放款双保费.json")
    private Resource orderWithDrawWithSubGuar;
    @Value("classpath:ppsyn/订单制放款双保费.json")
    private Resource orderPpsynWithSubGuar;

    @Test
    public void subGuarRepayRevokeTest(){
        String billNo = withDrawService.orderWithDraw(orderWithDrawWithSubGuar, orderPpsynWithSubGuar);
        repayService.repayPart(billNo);
        TNQOrderReq req = new TNQOrderReq();
        req.setBillNoList(Lists.newArrayList(billNo));
        req.setOrderType(Lists.newArrayList(OrderType.MANUAL_REPAY));
        req.setOrderStatus(Lists.newArrayList(OrderStatus.S));
        TNQOrderResp respInfo = (TNQOrderResp) tnqOrder.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());
        String exBizOrderId = respInfo.getOrderList().stream()
                .map(LoanOrderItem::getExBizOrderId)
                .filter(StringUtils::isNotBlank)
                .findFirst().get();
        this.repayRevoke(exBizOrderId);
    }

    @Test
    public void repayRevokeTest() {
        String exBizOrderId = "8434ef64-0367-4b33-9c06-74f8a6e5e386";
        this.repayRevoke(exBizOrderId);
    }

    @Test
    public void repayRevokeNegotiateTest() {
        String exBizOrderId = "cc104da2-2e44-460d-9826-8c5e92861265";
        this.repayRevoke(exBizOrderId);
    }

    private void repayRevoke(String exBizOrderId) {
        TNQOrderReq req = new TNQOrderReq();
        req.setExBizOrderId(exBizOrderId);
        TNQOrderResp respInfo = (TNQOrderResp) tnqOrder.process(req);
        BigDecimal dealAmt = respInfo.getOrderList().get(0).getDealAmt();
        IncomeOrderTrial incomeOrderTrial = JSONObject.parseObject(respInfo.getOrderList().get(0).getRepayInfo(), IncomeOrderTrial.class);

        IncomeOrderBo incomeOrderBo = new IncomeOrderBo();
        incomeOrderBo.setBillNo(incomeOrderTrial.getBillNo());
        incomeOrderBo.setStmtNo(incomeOrderTrial.getStmtNo());
        incomeOrderBo.setRepayAmount(incomeOrderTrial.getRepayAmount().intValue());

        List<IncomePlanBo> incomePlanTrialList = Lists.newArrayList();
        incomeOrderTrial.getIncomePlanTrialList().forEach(incomePlanTrial -> {
            IncomePlanBo incomePlanBo = new IncomePlanBo();
            incomePlanBo.setTermId(incomePlanTrial.getTermId());
            incomePlanBo.setStmtNo(incomePlanTrial.getStmtNo());
            incomePlanBo.setRepayAmount(incomePlanTrial.getRepayAmount().intValue());

            Map<String, RepayAmountInfoBo> repayAmountInfoMap = Maps.newHashMap();
            Map<String, cn.sunline.cls.own.service.api.tfc.repayIncome.proto.AdjustAmountInfoBo> adjustAmountInfoMap = incomePlanTrial.getAdjustAmountInfoMap();
            for (Map.Entry<String, cn.sunline.cls.own.service.api.tfc.repayIncome.proto.AdjustAmountInfoBo> entry : adjustAmountInfoMap.entrySet()) {
                String key = entry.getKey();
                cn.sunline.cls.own.service.api.tfc.repayIncome.proto.AdjustAmountInfoBo adjustAmountInfoBo = entry.getValue();
                RepayAmountInfoBo repayAmountInfoBo = new RepayAmountInfoBo();
                repayAmountInfoBo.setAmount(adjustAmountInfoBo.getPostValue().intValue());
                repayAmountInfoBo.setLeftAmount(adjustAmountInfoBo.getPostLeftValue().intValue());
                repayAmountInfoBo.setRepayValue(adjustAmountInfoBo.getRepayValue().intValue());
                repayAmountInfoMap.put(key, repayAmountInfoBo);
            }
            incomePlanBo.setRepayAmountInfoMap(repayAmountInfoMap);

            Map<String, RepayAmountInfoBo> subRepayAmountInfoMap = Maps.newHashMap();
            Map<String, cn.sunline.cls.own.service.api.tfc.repayIncome.proto.AdjustAmountInfoBo> subAdjustAmountInfoMap = incomePlanTrial.getSubAdjustAmountInfoMap();
            if (subAdjustAmountInfoMap != null && !subAdjustAmountInfoMap.isEmpty()) {
                for (Map.Entry<String, cn.sunline.cls.own.service.api.tfc.repayIncome.proto.AdjustAmountInfoBo> entry : subAdjustAmountInfoMap.entrySet()) {
                    String key = entry.getKey();
                    cn.sunline.cls.own.service.api.tfc.repayIncome.proto.AdjustAmountInfoBo adjustAmountInfoBo = entry.getValue();
                    RepayAmountInfoBo repayAmountInfoBo = new RepayAmountInfoBo();
                    repayAmountInfoBo.setAmount(adjustAmountInfoBo.getPostValue().intValue());
                    repayAmountInfoBo.setLeftAmount(adjustAmountInfoBo.getPostLeftValue().intValue());
                    repayAmountInfoBo.setRepayValue(adjustAmountInfoBo.getRepayValue().intValue());
                    subRepayAmountInfoMap.put(key, repayAmountInfoBo);
                }
                incomePlanBo.setSubRepayAmountInfoMap(subRepayAmountInfoMap);
            }

            incomePlanTrialList.add(incomePlanBo);

        });
        incomeOrderBo.setIncomePlanTrialList(incomePlanTrialList);
        // 协商还款入账明细
        List<IncomeNegotiatePlanTrialFeign> incomeNegotiatePlanTrialList = incomeOrderTrial.getIncomeNegotiatePlanTrialList().stream()
                .map(trial -> {
                    IncomeNegotiatePlanTrialFeign incomeNegotiatePlanTrial = new IncomeNegotiatePlanTrialFeign();
                    incomeNegotiatePlanTrial.setTermNo(trial.getTermNo());
                    incomeNegotiatePlanTrial.setAmount(trial.getAmount().intValue());
                    incomeNegotiatePlanTrial.setLeftAmount(trial.getLeftAmount().intValue());
                    incomeNegotiatePlanTrial.setRepayAmount(trial.getRepayAmount().intValue());
                    return incomeNegotiatePlanTrial;
                }).collect(Collectors.toList());
        incomeOrderBo.setIncomeNegotiatePlanTrialList(incomeNegotiatePlanTrialList);

        // 还款冲销试算
        RepayReserveReq repayReserveReq = new RepayReserveReq();
        repayReserveReq.setRevokeBizOrderId(UUID.randomUUID().toString());
        repayReserveReq.setExtBizOrderId(req.getExBizOrderId());
        repayReserveReq.setAmount(dealAmt.intValue());
        repayReserveReq.setIncomeOrderTrialList(Lists.newArrayList(incomeOrderBo));
        RepayReserveResp repayReserveResp = repayTrialFeignClientV2.reserveTrial(repayReserveReq);
        System.out.println(repayReserveResp);

        // 还款冲销
        TFCRepayRevokeReq repayRevokeReq = this.buildTfcRepayRevokeReq(repayReserveReq, repayReserveResp);
        TFCRepayRevokeResp repayRevokeResp = (TFCRepayRevokeResp) tfcRepayRevoke.process(repayRevokeReq);
        Assert.assertNotNull(repayRevokeResp);
        Assert.assertEquals("S_000", repayRevokeResp.getRespCode());
    }

    /**
     * 构建还款冲销请求对象
     *
     * @param reverseRepayReq
     * @param repayReserveResp
     * @return
     */
    private TFCRepayRevokeReq buildTfcRepayRevokeReq(RepayReserveReq reverseRepayReq, RepayReserveResp repayReserveResp) {
        TFCRepayRevokeReq tfcRepayRevokeReq = new TFCRepayRevokeReq();
        tfcRepayRevokeReq.setAmount(new BigDecimal(repayReserveResp.getAmount()));
        tfcRepayRevokeReq.setChannel("test");
        tfcRepayRevokeReq.setExtBizOrderId(repayReserveResp.getExtBizOrderId());
        tfcRepayRevokeReq.setRevokeBizOrderId(reverseRepayReq.getRevokeBizOrderId());
        List<IncomeOrderRevokeTrial> incomeOrderRevokeTrials = Lists.newArrayList();
        repayReserveResp.getIncomeOrderRevokeTrial().forEach(incomeOrderBo -> {
            List<IncomePlanRevokeTrial> incomePlanRevokeTrials = Lists.newArrayList();
            incomeOrderBo.getIncomePlanRevokeTrial().forEach(incomePlanBo -> {
                Map<String, AdjustAmountInfoBo> adjustAmountInfoMap = Maps.newHashMap();
                incomePlanBo.getAdjustAmountInfoMap().forEach((key, value) -> {
                    AdjustAmountInfoBo adjustAmountInfoBo = new AdjustAmountInfoBo();
                    adjustAmountInfoBo.setPreValue(new BigDecimal(value.getPreValue()));
                    adjustAmountInfoBo.setPostValue(new BigDecimal(value.getPostValue()));
                    adjustAmountInfoBo.setChangeValue(new BigDecimal(value.getChangeValue()));
                    adjustAmountInfoBo.setPreLeftValue(new BigDecimal(value.getPreLeftValue()));
                    adjustAmountInfoBo.setPostLeftValue(new BigDecimal(value.getPostLeftValue()));
                    adjustAmountInfoBo.setChangeLeftValue(new BigDecimal(value.getChangeLeftValue()));
                    adjustAmountInfoBo.setRepayValue(new BigDecimal(value.getRepayReserveValue()));
                    adjustAmountInfoBo.setReduceValue(BigDecimal.ZERO);
                    adjustAmountInfoBo.setRepayCouponDownValue(BigDecimal.ZERO);
                    adjustAmountInfoBo.setRepayCouponReverseValue(BigDecimal.ZERO);
                    adjustAmountInfoMap.put(key, adjustAmountInfoBo);
                });
                Map<String, AdjustAmountInfoBo> subAdjustAmountInfoMap = Maps.newHashMap();
                incomePlanBo.getSubAdjustAmountInfoMap().forEach((key, value) -> {
                    AdjustAmountInfoBo adjustAmountInfoBo = new AdjustAmountInfoBo();
                    adjustAmountInfoBo.setPreValue(new BigDecimal(value.getPreValue()));
                    adjustAmountInfoBo.setPostValue(new BigDecimal(value.getPostValue()));
                    adjustAmountInfoBo.setChangeValue(new BigDecimal(value.getChangeValue()));
                    adjustAmountInfoBo.setPreLeftValue(new BigDecimal(value.getPreLeftValue()));
                    adjustAmountInfoBo.setPostLeftValue(new BigDecimal(value.getPostLeftValue()));
                    adjustAmountInfoBo.setChangeLeftValue(new BigDecimal(value.getChangeLeftValue()));
                    adjustAmountInfoBo.setRepayValue(new BigDecimal(value.getRepayReserveValue()));
                    adjustAmountInfoBo.setReduceValue(BigDecimal.ZERO);
                    adjustAmountInfoBo.setRepayCouponDownValue(BigDecimal.ZERO);
                    adjustAmountInfoBo.setRepayCouponReverseValue(BigDecimal.ZERO);
                    subAdjustAmountInfoMap.put(key, adjustAmountInfoBo);
                });
                IncomePlanRevokeTrial revokeTrial = new IncomePlanRevokeTrial();
                revokeTrial.setTermId(incomePlanBo.getTermId());
                revokeTrial.setStmtNo(incomePlanBo.getStmtNo());
                revokeTrial.setAdjustAmountInfoMap(adjustAmountInfoMap);
                revokeTrial.setSubAdjustAmountInfoMap(subAdjustAmountInfoMap);

                incomePlanRevokeTrials.add(revokeTrial);
            });
            List<IncomeNegotiatePlanRevokeTrial> incomeNegotiatePlanRevokeTrial = Lists.newArrayList();
//            final List<ReserveNegotiatePlanBo> negotiatePlanBos = incomeOrderBo.getNegotiatePlanBos();
//            if (CollectionUtils.isNotEmpty(negotiatePlanBos)) {
//                incomeNegotiatePlanRevokeTrial.addAll(negotiatePlanBos.stream().map(plan -> {
//                    IncomeNegotiatePlanRevokeTrial trial = new IncomeNegotiatePlanRevokeTrial();
//                    trial.setTermNo(plan.getTermNo());
//                    trial.setAmount(new BigDecimal(plan.getAmount()));
//                    trial.setLeftAmount(new BigDecimal(plan.getLeftAmount()));
//                    trial.setRepayAmount(new BigDecimal(plan.getReverseRepayAmt()));
//                    return trial;
//                }).collect(Collectors.toList()));
//            }
            IncomeOrderRevokeTrial incomeOrderRevokeTrial = new IncomeOrderRevokeTrial();
            incomeOrderRevokeTrial.setBillNo(incomeOrderBo.getBillNo());
            incomeOrderRevokeTrial.setStmtNo(incomeOrderBo.getStmtNo());
            incomeOrderRevokeTrial.setRepayAmount(new BigDecimal(incomeOrderBo.getRepayAmount()));
            incomeOrderRevokeTrial.setIncomePlanRevokeTrial(incomePlanRevokeTrials);
            incomeOrderRevokeTrial.setIncomeNegotiatePlanRevokeTrial(incomeNegotiatePlanRevokeTrial);
            incomeOrderRevokeTrials.add(incomeOrderRevokeTrial);
        });
        tfcRepayRevokeReq.setIncomeOrderRevokeTrial(incomeOrderRevokeTrials);
        return tfcRepayRevokeReq;
    }
}
