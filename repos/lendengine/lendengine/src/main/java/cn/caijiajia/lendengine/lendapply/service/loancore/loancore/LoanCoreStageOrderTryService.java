package cn.caijiajia.lendengine.lendapply.service.loancore.loancore;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowBizPojoGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.ProductSubCdInfo;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.loan.*;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.feignclient.model.tfd.TFDSetupWithdrawRespFeign;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * 核心订单创建服务
 *
 * @author limingliang
 */
@Slf4j
@Service
public class LoanCoreStageOrderTryService {

    @Autowired
    private LoanCoreService loanCoreService;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    private BizFlowBizPojoGetter bizFlowBizPojoGetter;

    @Autowired
    private FundConfigService fundConfigService;

    public void createOrderForStageOrder(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo = stageOrderTryPrepare(input, lendApplyBo);
        updateApplyTime(tfdSetupWithdrawReqBo, input, lendApplyBo);
        loanCoreService.setupWithdrawForOrder(tfdSetupWithdrawReqBo);
    }

    private void updateApplyTime(TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo, LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        if (BizFlowFieldGetter.manualRebuildOrder(input, lendApplyBo)) {
            LELog.error(log, null, () -> LogPayLoad.of("手动重建订单, 手动设置创建订单时间", input));
            tfdSetupWithdrawReqBo.setApplyDate(lendApplyBo.fetchTime().getApplyTime());
        }
    }

    public void createOrderForBill(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo = stageOrderTryPrepare(input, lendApplyBo);
        String contractNo = resolveContractNo(input.getUid(), tfdSetupWithdrawReqBo);
        tfdSetupWithdrawReqBo.setContractNo(contractNo);
        loanCoreService.withdrawForBillWithContract(tfdSetupWithdrawReqBo);
    }

    private TFDSetupWithdrawReqBo stageOrderTryPrepare(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        Args.notBlank(lendRecordDataBo.getBank(), "bank");
        Args.notBlank(lendRecordDataBo.getAssetId(), "assetId");
        OrderInfoLCBo stageOrderInfo = buildTryOrderInfoLCBo(input, lendApplyBo);
        trialOrderInfoLCBo(stageOrderInfo, lendApplyBo);
        return buildTFDSetupWithdrawReqBo(stageOrderInfo, input, lendApplyBo);
    }


    private String resolveContractNo(String uid, TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo) {
        TNQContractRespFeign tnqContractResp = loanCoreService.queryTNQContractForBill(uid, tfdSetupWithdrawReqBo.getProductGroupCd());
        String contractNo;
        // 如果不存在合同，进行开户
        if (!LoanService.validateContract(tnqContractResp)) {
            contractNo = openAccount(uid, tfdSetupWithdrawReqBo);
        } else {
            contractNo = tnqContractResp.getContrList().get(0).getContrNo();
        }
        return contractNo;
    }

    private String openAccount(String uid, TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo) {
        TFDSetupWithdrawRespFeign tfdSetupWithdrawResp = loanCoreService.openAccount(uid, tfdSetupWithdrawReqBo.getChannel(), tfdSetupWithdrawReqBo.getProductGroupCd());
        if (tfdSetupWithdrawResp == null || Strings.isNullOrEmpty(tfdSetupWithdrawResp.getContrNo())) {
            LoanCoreInterfaceErrorUtil.throwExceptionByErrorCode(tfdSetupWithdrawResp);
            throw ExceptionUtils.newClientException(ErrorRspCode.OPEN_ACCOUNT_ERROR);
        }
        return tfdSetupWithdrawResp.getContrNo();
    }

    private OrderInfoLCBo buildTryOrderInfoLCBo(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        return OrderInfoLCBo.builder()
                .businessType(account.getAccountType())
                .bank(lendRecordDataBo.getBank())
                .assetId(lendRecordDataBo.getAssetId())
                .principal(BizFlowFieldGetter.lendAmount(input, lendApplyBo))
                .stage(BizFlowFieldGetter.stage(input, lendApplyBo))
                .uid(input.getUid())
                .channel(LendSourceService.getChannel(lendApplyBo.getLendSource()))
                .product(Optional.ofNullable(account.getProduct()).map(Enum::name).orElse(null))
                .orderNo(lendApplyBo.getStageOrderNo())
                .build();
    }

    private void trialOrderInfoLCBo(OrderInfoLCBo stageOrderInfo, LendApplyBo lendApplyBo) {
        BigDecimal annualFeeRate = new BigDecimal(lendApplyBo.fetchLendRecordDataBo().getAnnualFeeRate());
        stageOrderInfo.setRiskIntRate(LEUtils.divide100WithHalfUp(annualFeeRate));
//        stageOrderInfo.setFundDepIntRate(stageFeeRate.getAnnualFeeRate());
        stageOrderInfo.setFundCostIntRate(LEUtils.divide100WithHalfUp(configFunctions.safetyCapitalIrr(stageOrderInfo.getBank(), stageOrderInfo.getAssetId())));
    }

    private TFDSetupWithdrawReqBo buildTFDSetupWithdrawReqBo(OrderInfoLCBo orderInfoLCBo, LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();

        ProductSubCdInfo productSubCdInfo = lendBizCacheProxyService.safetyProductSubCdInfo(input.getBizSerial(), account.getProductCd(), BizFlowFieldGetter.stage(input, lendApplyBo), null, input.getCycleInterval(), input.getCycleType());
        Coupon couponInput = bizFlowBizPojoGetter.notSpecialCoupon(input, lendApplyBo).orElse(null);
        CardBo lendCardInput = bizFlowBizPojoGetter.lendCard(input, lendApplyBo).orElse(null);

        TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo = new TFDSetupWithdrawReqBo();
        tfdSetupWithdrawReqBo.setCreationSerial(input.getBizSerial());
        tfdSetupWithdrawReqBo.setUid(input.getUid());
        tfdSetupWithdrawReqBo.setPrincipal(orderInfoLCBo.getPrincipal());
        tfdSetupWithdrawReqBo.setStage(orderInfoLCBo.getStage());
        tfdSetupWithdrawReqBo.setBusinessType(orderInfoLCBo.getBusinessType());
        tfdSetupWithdrawReqBo.setChannel(orderInfoLCBo.getChannel());
        tfdSetupWithdrawReqBo.setProduct(orderInfoLCBo.getProduct());
        tfdSetupWithdrawReqBo.setFeeType("LOAN");
        tfdSetupWithdrawReqBo.setBank(orderInfoLCBo.getBank());
        tfdSetupWithdrawReqBo.setAssetId(orderInfoLCBo.getAssetId());
        tfdSetupWithdrawReqBo.setOriginalOrderNo(orderInfoLCBo.getOrderNo());
        tfdSetupWithdrawReqBo.setIgnoreLimit(true);
        tfdSetupWithdrawReqBo.setCusOrderNo(lendApplyBo.getCusOrderNo());

        tfdSetupWithdrawReqBo.setRiskIntRate(orderInfoLCBo.getRiskIntRate());
        tfdSetupWithdrawReqBo.setFundCostIntRate(orderInfoLCBo.getFundCostIntRate());
        tfdSetupWithdrawReqBo.setInterestRate(orderInfoLCBo.getInterestRate());

        tfdSetupWithdrawReqBo.setProductGroupCd(productSubCdInfo.getProductGroupCd());
        tfdSetupWithdrawReqBo.setProductCd(productSubCdInfo.getProductCd());
        tfdSetupWithdrawReqBo.setProductSubCd(productSubCdInfo.getProductSubCd());
        tfdSetupWithdrawReqBo.setRepayMethod(RepayMethod.valueOf(productSubCdInfo.getRepayMethod()));

        FundConfigBasicConfig basicConfig = fundConfigService.getBasicConfig(orderInfoLCBo.getBank(), orderInfoLCBo.getAssetId());
        Boolean jointLoan = basicConfig.getPartnerBasicConfigModule().getJointLoan();
        // 传到核心系统
        tfdSetupWithdrawReqBo.setJointLoan(jointLoan);
        if (couponInput != null) {
            cn.caijiajia.loan.common.Coupon coupon = new cn.caijiajia.loan.common.Coupon();
            coupon.setCouponId(couponInput.getCouponId());
            coupon.setCouponTypeEnum(cn.caijiajia.loan.common.constants.CouponTypeEnum.valueOf(couponInput.getCouponType().toString()));
            coupon.setUseConditions(couponInput.getUseConditions());
            coupon.setValue(couponInput.getValue());
            tfdSetupWithdrawReqBo.setCoupon(coupon);
        }
        if (lendCardInput != null) {
            CreateOrderRequest.LendCard lendCard = CreateOrderRequest.LendCard.builder()
                    .id(lendCardInput.getCardId())
                    .type(lendCardInput.getCardType())
                    .build();
            tfdSetupWithdrawReqBo.setLendCard(lendCard);
        }
        if (input.getCycleInterval() != null && StringUtils.isNotBlank(input.getCycleType())) {
            tfdSetupWithdrawReqBo.setCycleInterval(input.getCycleInterval());
        }
        return tfdSetupWithdrawReqBo;
    }
}
