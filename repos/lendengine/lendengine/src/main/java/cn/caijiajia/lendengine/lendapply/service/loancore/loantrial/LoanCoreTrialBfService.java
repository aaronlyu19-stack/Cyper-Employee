package cn.caijiajia.lendengine.lendapply.service.loancore.loantrial;

import cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum;
import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.bo.TransResult;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.base.BfLendApplyBaseDoLendResultModule;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.loantrial.LoanCoreTrialService;
import cn.caijiajia.lendengine.service.loantrial.dto.req.BankStagePlanForTrialReq;
import cn.caijiajia.lendengine.service.loantrial.dto.req.LeLoanTrialReq;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <ol>
 * <li>cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq  ->  cn.caijiajia.loan.common.req.loantrial.LendTrialReq  ->  cn.caijiajia.loan.common.req.loantrial.LoanTrialReq</li>
 * <li>uid  ->  uid  ->  uid</li>
 * <li>principal  ->  LendDetail.principal  ->  principal</li>
 * <li>businessType  ->  businessType  ->  businessType</li>
 * <li>lendDate  ->  lendDate  ->  lendDate</li>
 * <li>bank  ->  LendDetail.bank  ->  bank</li>
 * <li>assetId  ->  LendDetail.assetId  ->  assetId</li>
 * <li>totalStage  ->  totalStage  ->  totalStage</li>
 * <li>coupon  ->  coupon  ->  coupon</li>
 * <li>无  ->  product  ->  product</li>
 * <li>->    ->
 * <li>->    ->
 * <li>账期制时，取accountConfig</li>
 * <li>NumberArithmeticUtils.divide100(annualFeeRate「设定年化费率」)</li>
 * <li>productGroupCd</li>
 * <li>productCd</li>
 * <li>productSubCd</li>
 * </ol>
 * <p>
 *   todolml 注意该字段取值的正确性，是否改为取设定年化费率
 *     loanTrialReq.setAnnualFeeRate(LEUtils.divide100(lendRecordDataBo.getAnnualFeeRate()));
 * <p>
 *     todolml 是否所有重资产资方均有该字段
 *    loanTrialReq.setLendDate(lendRecordDataBo.fetchDockingResult().getBizDate());
 *
 * @author limingliang
 */
@Slf4j
@Service
public class LoanCoreTrialBfService {

    @Autowired
    private LoanCoreTrialService loanCoreTrialService;

    /**
     * 使用交易满减券时，不传入优惠券，金额传入减免后的值
     */
    public LeLoanTrialResp trialBeforeLend(LendApplyBo lendApplyBo, LendApplyCommitInput input, Coupon coupon, String flowScene) {
        LeLoanTrialReq req = buildLeLoanTrialReq(lendApplyBo, input, coupon, flowScene);
        req.setLendDate(new Date());
        req.setLendTrialScene(LendTrialSceneEnum.LEND_TRIAL);
        return loanCoreTrialService.trial(req);
    }

    /**
     * 借款后试算注意点：
     * 1. lendDate必须准确传递
     * 2. 使用交易满减券时，不传入优惠券，金额传入减免后的值
     */
    public LeLoanTrialResp trial(LendApplyBo lendApplyBo, LendApplyCommitInput input, Coupon coupon, String flowScene) {
        LeLoanTrialReq req = buildLeLoanTrialReq(lendApplyBo, input, coupon, flowScene);
        req.setLendDate(BizFlowFieldGetter.dockingLendDate(input, lendApplyBo));
        req.setLendTrialScene(LendTrialSceneEnum.LEND_INCOME);
        req.setFlowScene(LoanServiceMapLeSceneEnum.HEAVY_IN_COME.getCode());
        return loanCoreTrialService.trial(req);
    }

    private LeLoanTrialReq buildLeLoanTrialReq(LendApplyBo lendApplyBo, LendApplyCommitInput input, Coupon coupon, String flowScene) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();

        LeLoanTrialReq req = new LeLoanTrialReq();
        req.setUid(input.getUid());
        req.setBizSerial(lendApplyBo.getParentBizSerial());
        req.setTotalStage(BizFlowFieldGetter.stage(input, lendApplyBo));
        req.setPrincipal(BizFlowFieldGetter.lendAmount(input, lendApplyBo));
        req.setAccountType(account.getAccountType());
        req.setProductCd(account.getProductCd());
        req.setAnnualFeeRate(LEUtils.safetyDivide100(lendRecordDataBo.getAnnualFeeRate()).toString());
        req.setCoupon(coupon);
        req.setBank(lendRecordDataBo.getBank());
        req.setAssetId(lendRecordDataBo.getAssetId());
        List<BankStagePlanForTrialReq> stagePlanForTrialReqList = buildBankStagePlanList(lendRecordDataBo.fetchDockingResult().getBankStageOrderBo());
        req.setBankStagePlanForTrialReqList(stagePlanForTrialReqList);
        req.setExtInfo(LEUtils.toStr(input.getExtField().get("tradeExtends")));
        req.setCycleInterval(input.getCycleInterval());
        req.setCycleType(input.getCycleType());
        req.setFlowScene(flowScene);

        traceForTradeFullMinusCoupon(coupon, lendApplyBo.fetchAmount().getLendAmount());
        return req;
    }

    private void traceForTradeFullMinusCoupon(Coupon coupon, Integer lendAmount) {
        if (coupon == null || lendAmount == null) {
            return;
        }

        if (LendUtils.isTradeFullMinusCoupon(coupon.getCouponType())) {
            LELog.error(log, null, () -> LogPayLoad.of(ErrorRspCode.TRADE_FULL_MINUS_COUPON_TRIAL_ERROR.getMsg(), coupon, lendAmount));
            throw ExceptionUtils.newClientException(ErrorRspCode.TRADE_FULL_MINUS_COUPON_TRIAL_ERROR);
        }
    }

    /**
     * 兼容老逻辑，此处改不了
     */
    @SuppressWarnings({"java:S1168", "DuplicatedCode"})
    private List<BankStagePlanForTrialReq> buildBankStagePlanList(BankStageOrderBo bankStageOrderBo) {
        if (bankStageOrderBo == null) {
            return null;
        }

        return bankStageOrderBo.getStagePlans().stream().map(item -> {
            BankStagePlanBo.BalanceItem balanceItem = CollectionUtils.isEmpty(item.getComponents()) ?
                    new BankStagePlanBo.BalanceItem() : item.getComponents().stream()
                    .filter(it -> ComponentsEnum.WARRANTY_FEE.name().equals(it.getType()))
                    .findFirst()
                    .orElse(new BankStagePlanBo.BalanceItem());
            return BankStagePlanForTrialReq.builder()
                    .stageNo(item.getStageNo())
                    .principal(item.getPrincipal())
                    .interest(item.getInterest())
                    .repaymentDate(item.getRepayDate())
                    .warrantyFee(balanceItem.getAmount())
                    .build();
        }).collect(Collectors.toList());
    }

}
