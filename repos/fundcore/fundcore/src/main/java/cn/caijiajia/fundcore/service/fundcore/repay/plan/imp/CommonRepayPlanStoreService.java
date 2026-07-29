package cn.caijiajia.fundcore.service.fundcore.repay.plan.imp;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.feecalculator.common.bo.EqualPrincipalAndEqualFee;
import cn.caijiajia.feecalculator.common.req.LendingTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendingTrialResp;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreInfoBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.ConfigsService;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BankSupportEnum;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.feecalculator.FeeCalculatorFeignClient;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.IRepayPlanStoreService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.BankSupportEnumUtils;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import cn.caijiajia.productconfig.common.constant.RateType;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.TOKEN;


/**
 * 通用还款计划落库实现类
 *
 * @Author wangjingyuan
 * @Date 2019-04-12 11:14
 * @Version 1.0
 **/
@Slf4j
@Service
public class CommonRepayPlanStoreService implements IRepayPlanStoreService {

    /**
     * 还款计划来源于资方
     */
    private static final String REPAY_SYNC_BANK = "BANK";

    @Autowired
    private ConfigsService configsService;
    @Autowired
    private Configs configs;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private BankInfoConfigs bankInfoConfigs;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    /**
     * 根据指定利率调用feecalculator生成等额本息还款计划
     */
    private static final String REPAY_SYNC_FEE_CALC = "FEECALC";

    @Autowired
    private FeeCalculatorFeignClient feeCalculatorFeignClient;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    protected StagePlanService stagePlanService;

    /**
     * 支持粤财资方
     *
     * @param bank 资方
     * @return true：支持资方；false：不支持资方
     */
    @Override
    public boolean supportBank(String bank) {
        return BankSupportEnum.YUECAI != BankSupportEnumUtils.getBankSupportEnum(bank);
    }

    /**
     * 粤财还款计划落库
     *
     * @param infoBo
     * @return
     */
    @Override
    public RepayPlanStoreResult queryRepayPlan(RepayPlanStoreInfoBo infoBo) {
        String bank = infoBo.getBank();
        String repaySyncConfig = configsService.getRepayPlanSource(bank, infoBo.getAssetId());
        Date actualLendDt = infoBo.getActualLendDt();
        // 使用loancore的还款计划
        if (!Strings.isNullOrEmpty(repaySyncConfig) && CommonConstant.REPAY_SYNC_LOANCORE.equals(repaySyncConfig)) {
            List<StagePlanBo> stagePlanBos = infoBo.getRepayPlans();

            // lendForm中的还款计划为空
            if (CollectionUtils.isEmpty(stagePlanBos)) {
                return RepayPlanStoreResult.builder()
                        .status(StatusEnum.FAIL).retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                        .retMsg("还款计划列表为空").build();
            }

            BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig().get(bank);
            int repayDtNm = bankInfoConfig.getRepayDtDelay();
            List<RepayPlanStoreResult.RepayPlan> repayPlans = stagePlanBos.stream().map(planBo -> {
                Integer fee = planBo.getFee();
                Integer principal = planBo.getPrincipal();
                Integer totalAmt = fee + principal;
                Date repayDt = new DateTime(actualLendDt).plusMonths(planBo.getStage()).plusDays(repayDtNm).toDate();
                return RepayPlanStoreResult.RepayPlan.builder()
                        .fund(bank).totalAmount(totalAmt).interest(fee)
                        .principal(principal)
                        // 计算新的还款日期
                        .repayDate(repayDt)
                        .totalStage(planBo.getTotalStage()).stageNo(planBo.getStage())
                        .build();
            }).collect(Collectors.toList());

            return RepayPlanStoreResult.builder()
                    .status(StatusEnum.SUCCESS).retCode("0000").retMsg("成功")
                    .plans(repayPlans)
                    .build();
        }
        // 查询资方还款计划
        else if (Strings.isNullOrEmpty(repaySyncConfig) || REPAY_SYNC_BANK.equals(repaySyncConfig)) {
            JSONObject dataJson = (JSONObject) JSONObject.toJSON(infoBo);
            if (BankEnum.ZBANK.name().equals(bank)) {
                dataJson.put(GwParamKeyConstant.REQUEST_NO, sequenceUtil.getSeqNo(bank, BizSupportEnum.REPAY_PLAN));
            }
            dataJson.put(GwParamKeyConstant.ID_CARD_NO, infoBo.getLendForm().getIdNo());
            dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bank));
            dataJson.put(GwParamKeyConstant.CREDIT_NO, infoBo.getCreditNo());
            JSONObject reqJson = new JSONObject();
            reqJson.put(GwParamKeyConstant.TIMESTAMP, String.valueOf(DateUtils.getCurrentTimestamp()));
            reqJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bank));
            reqJson.put(GwParamKeyConstant.DATA, dataJson);
            reqJson.put(GwParamKeyConstant.ORDER_NO, infoBo.getLendForm().getStageOrderNo());
            reqJson.put(GwParamKeyConstant.UID, infoBo.getUid());
            reqJson.put(GwParamKeyConstant.LOAN_NO, infoBo.getLoanNo());
            reqJson.put(TOKEN, infoBo.getDataJson().getString(TOKEN));
            reqJson.put(GwParamKeyConstant.BANK_ACCOUNT_NO, infoBo.getBankAccountNo());
            reqJson.put(GwParamKeyConstant.FUND_ORDER_NO, infoBo.getFundOrderNo());

            return fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.REPAY_PLAN_QUERY,
                    JSONObject.toJSONString(reqJson), RepayPlanStoreResult.class);
        }
        // 根据指定利率调用feecalculator生成等额本息还款计划
        else if (Strings.isNullOrEmpty(repaySyncConfig) || REPAY_SYNC_FEE_CALC.equals(repaySyncConfig)) {

            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(infoBo.getOrderNo());
            //构建请求参数
            EqualPrincipalAndEqualFee equalPrincipalAndEqualFee = new EqualPrincipalAndEqualFee();
            equalPrincipalAndEqualFee.setMultiple(new BigDecimal(1));
            Map<RateType, BigDecimal> rate = new HashMap<>();
            rate.put(RateType.YearRate, new BigDecimal(configs.getFundInterestRate().get(bank)).divide(BigDecimal.valueOf(100)));
            equalPrincipalAndEqualFee.setTotalStage(order.getTotalStage());
            equalPrincipalAndEqualFee.setPrincipal(order.getAmount());
            equalPrincipalAndEqualFee.setRate(rate);
            equalPrincipalAndEqualFee.setAnnualFeeRate(new BigDecimal(configs.getFundInterestRate().get(bank)).divide(BigDecimal.valueOf(100)));

            List<LendingTrialReq.LendingTrial> lendingTrials = new ArrayList<>();
            LendingTrialReq.LendingTrial lendingTrial = new LendingTrialReq.LendingTrial();
            lendingTrial.setEqualPrincipalAndEqualFee(equalPrincipalAndEqualFee);
            lendingTrial.setType(CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE);
            lendingTrials.add(lendingTrial);
            LendingTrialReq lendingTrialReq = LendingTrialReq.builder().coupon(null).lendingTrials(lendingTrials).build();
            LendingTrialResp lendingTrialResp = feeCalculatorFeignClient.getLendTrial(lendingTrialReq);

            BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig().get(bank);
            int repayDtNm = bankInfoConfig == null ? 0 : bankInfoConfig.getRepayDtDelay();

            //分期信息
            List<RepayPlanStoreResult.RepayPlan> repayPlans = new ArrayList<>();
            for (LendingTrialResp.LendPlanTrial stagePlan : lendingTrialResp.getTrialPlans()) {
                RepayPlanStoreResult.RepayPlan result = new RepayPlanStoreResult.RepayPlan();
                result.setStageNo(stagePlan.getStageNo());
                result.setTotalAmount(stagePlan.getTotalAmount());
                result.setPrincipal(stagePlan.getPrincipal());
                result.setInterest(stagePlan.getFee());
                result.setRepayDate(new DateTime(stagePlan.getRepaymentDate()).plusDays(repayDtNm).toDate());
                repayPlans.add(result);
            }

            return RepayPlanStoreResult.builder()
                    .status(StatusEnum.SUCCESS).retCode("0000").retMsg("成功")
                    .plans(repayPlans)
                    .build();
        }
        // 不支持的还款计划来源
        else {
            throw new CjjServerException(ErrorResponse.NO_SUPPORT_CODE, "不支持的还款计划来源");
        }
    }

    /**
     * 还款计划推送至资方
     *
     * @param stagePlanList
     * @param lendTransBo
     * @return
     */
    @Override
    public RepayPlanStoreResult syncRepaymentPlan(List<StagePlan> stagePlanList, LendTransBo lendTransBo) {
        JSONObject dataJson = new JSONObject();
        LendForm lendForm = lendTransBo.getLendForm();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 用户ID
        String uid = lendForm.getUid();
        // 支持的银行卡
        String bankSupport = lendForm.getBank();
        dataJson.put(GwParamKeyConstant.BIZ_SERIAL, lendForm.getBizSerial());
        dataJson.put(GwParamKeyConstant.ORDER_NO, orderNo);
        dataJson.put(GwParamKeyConstant.UID, uid);
        dataJson.put(GwParamKeyConstant.BANK, bankSupport);
        dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));
        dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bankSupport));
        dataJson.put(GwParamKeyConstant.LEND_QUERY_BO, JSONObject.toJSON(lendTransBo.getLendProcess().getLendResult()));
        dataJson.put(GwParamKeyConstant.REPAY_PLANS, stagePlanList);
        dataJson.put(GwParamKeyConstant.CONTRACT_NO, lendTransBo.getContractNo());
        dataJson.put(GwParamKeyConstant.ASSET_ID, lendForm.getAssetId());
        return fundGatewayAdaptor.sendMsg(bankSupport, TransCodeEnum.REPAY_PLAN_SYNC, JSONObject.toJSONString(dataJson), RepayPlanStoreResult.class);
    }

    @Override
    public List<StagePlan> updateLocalPlanByBankPlan(RepayPlanStoreResult repayPlanStoreResult, StageOrder stageOrder) {
        return stagePlanService.updateLocalPlanByBankPlan(repayPlanStoreResult, stageOrder);
    }

    /**
     * 还款结果推送
     *
     * @param repayTransBo
     * @return
     */
    @Override
    public RepayPlanStoreResult syncRepaymentDetail(RepayTransBo repayTransBo) {
        return fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY, JSONObject.toJSONString(repayTransBo), RepayPlanStoreResult.class);
    }


}
