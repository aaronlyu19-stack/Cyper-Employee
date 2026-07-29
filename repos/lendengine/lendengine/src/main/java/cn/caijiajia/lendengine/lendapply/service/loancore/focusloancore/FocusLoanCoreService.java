package cn.caijiajia.lendengine.lendapply.service.loancore.focusloancore;

import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowBizPojoGetter;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.ProductSubCdInfo;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.service.loan.*;
import cn.caijiajia.loan.common.constants.OrderTypeEnum;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.sunline.cls.base.service.api.comm.loan.proto.BankAgreementRateReq;
import cn.sunline.cls.base.service.api.comm.loan.proto.BankCoupon;
import cn.sunline.cls.base.service.api.comm.loan.proto.BankPenaltyConfigs;
import cn.sunline.cls.base.service.api.comm.loan.proto.BankWithdrawReq;
import cn.sunline.cls.base.service.api.tfb.BankScheduleReq;
import cn.sunline.cls.base.service.api.tfb.TFBSynPayReq;
import cn.sunline.cls.param.enums.CouponTypeEnum;
import cn.sunline.cls.param.enums.RepayMethod;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author limingliang
 */
@Slf4j
@Service
@SuppressWarnings({"DuplicatedCode", "AlibabaLowerCamelCaseVariableNaming"})
public class FocusLoanCoreService {

    @Autowired
    private BizFlowBizPojoGetter bizFlowBizPojoGetter;

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    private LoanService loanService;

    @Autowired
    private LoanCoreService loanCoreService;

    @Autowired
    private ModelMapper modelMapper;

    public void toTFBSynPayConfirmReq(NewConfirmOrderReq confirmOrderReq, OrderInfoLCBo stageOrderInfo, LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        ProductSubCdInfo productSubCdInfo = lendBizCacheProxyService.safetyProductSubCdInfo(input.getBizSerial(), lendApplyBo.fetchAccount().getProductCd(), stageOrderInfo.getStage(), null, input.getCycleInterval(), input.getCycleType());

        TFBSynPayReq tfbppSynReq = new TFBSynPayReq();
        tfbppSynReq.setUid(input.getUid());

        BankAgreementRateReq agreementRateReq = new BankAgreementRateReq();
        agreementRateReq.setFundCostIntRate(stageOrderInfo.getFundCostIntRate());
        agreementRateReq.setInterestRate(stageOrderInfo.getInterestRate());
        agreementRateReq.setRiskIntRate(stageOrderInfo.getRiskIntRate());
        tfbppSynReq.setAgreementRateReq(agreementRateReq);
        tfbppSynReq.setProductGroupCd(productSubCdInfo.getProductGroupCd());
        tfbppSynReq.setExBizOrderId(confirmOrderReq.getCreationSerial());
        tfbppSynReq.setDealTime(confirmOrderReq.getLendDate() == null ? new Date() : confirmOrderReq.getLendDate());
        //成功码
        tfbppSynReq.setRespCode(TFBPPSynStatusEnum.S_000.name());
        tfbppSynReq.setRespDesc(TFBPPSynStatusEnum.S_000.getDesc());
        tfbppSynReq.setWithdrawReq(buildWithdrawReqForFocus(stageOrderInfo, input, lendApplyBo, productSubCdInfo));
        if (confirmOrderReq.getCouponInput() != null) {
            tfbppSynReq.setCoupon(buildBankCoupon(confirmOrderReq.getCouponInput()));
        } else if (confirmOrderReq.getCoupon() != null) {
            LELog.warn(log, null, () -> "此逻辑不应该走到 Coupon");
            tfbppSynReq.setCoupon(modelMapper.map(confirmOrderReq.getCoupon(), BankCoupon.class));
        }
        List<BankScheduleReq> scheduleBos = new ArrayList<>();
        stageOrderInfo.getStagePlanNewBos().forEach(item -> scheduleBos.add(loanCoreService.toTFBPPSynScheduleLendReqForFocusLoan(item)));
        tfbppSynReq.setScheduleList(scheduleBos);

        tfbppSynReq.setLoanConfigs(BankPenaltyConfigs.builder()
                .penaltyComponents(stageOrderInfo.getLoanConfigs().getPenaltyConfigs() == null ? null : stageOrderInfo.getLoanConfigs().getPenaltyConfigs().getPenaltyComponents())
                .penaltyRate(stageOrderInfo.getLoanConfigs().getPenaltyConfigs() == null ? null : stageOrderInfo.getLoanConfigs().getPenaltyConfigs().getPenaltyRate())
                .build());
        loanService.sendFocusLoanProxy(tfbppSynReq);
    }

    private BankCoupon buildBankCoupon(Coupon couponInput) {
        BankCoupon bankCoupon = new BankCoupon();
        bankCoupon.setCouponId(couponInput.getCouponId());
        bankCoupon.setCouponTypeEnum(CouponTypeEnum.valueOf(couponInput.getCouponType().name()));
        bankCoupon.setUseConditions(couponInput.getUseConditions());
        bankCoupon.setValue(couponInput.getValue());
        return bankCoupon;
    }

    private BankWithdrawReq buildWithdrawReqForFocus(OrderInfoLCBo stageOrderInfo, LendApplyCommitInput input, LendApplyBo lendApplyBo, ProductSubCdInfo productSubCdInfo) {
        BankWithdrawReq withdrawLCReq = new BankWithdrawReq();
        withdrawLCReq.setBillNo(lendApplyBo.getStageOrderNo());
        //对客订单号
        withdrawLCReq.setCusOrderNo(lendApplyBo.getCusOrderNo());
        withdrawLCReq.setBank(stageOrderInfo.getBank());
        withdrawLCReq.setAssetId(stageOrderInfo.getAssetId());
        withdrawLCReq.setProductCd(productSubCdInfo.getProductCd());
        withdrawLCReq.setProductSubCd(productSubCdInfo.getProductSubCd());
        withdrawLCReq.setBussinessType(stageOrderInfo.getBusinessType());
        withdrawLCReq.setApplyDate(lendApplyBo.fetchTime().getApplyTime());
        withdrawLCReq.setBankCardId(bizFlowBizPojoGetter.lendCard(input, lendApplyBo).map(CardBo::getCardId).orElse(null));
        withdrawLCReq.setLoanTerm(stageOrderInfo.getStage());
        withdrawLCReq.setWithdrawAmt(BigDecimal.valueOf(stageOrderInfo.getPrincipal()));
        withdrawLCReq.setRepayMethod(RepayMethod.valueOf(productSubCdInfo.getRepayMethod()));
        withdrawLCReq.setExtOrderType(OrderTypeEnum.NORMAL.name());
        withdrawLCReq.setChannel(stageOrderInfo.getChannel());
        return withdrawLCReq;
    }
}
