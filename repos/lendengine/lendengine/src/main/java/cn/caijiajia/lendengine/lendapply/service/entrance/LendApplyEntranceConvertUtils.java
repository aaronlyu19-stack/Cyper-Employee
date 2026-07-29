package cn.caijiajia.lendengine.lendapply.service.entrance;

import cn.caijiajia.lendengine.constant.LendResultType;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.output.LendApplyCommitOutput;
import cn.caijiajia.lendengine.service.lend.bo.LendInput;
import cn.caijiajia.lendengine.service.lend.bo.LendResult;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.loan.common.constants.OrderTypeEnum;
import cn.caijiajia.loan.common.resp.order.CreateOrderResp;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import org.apache.commons.lang3.StringUtils;

/**
 * @author limingliang
 */
public class LendApplyEntranceConvertUtils {

    private LendApplyEntranceConvertUtils() {
    }

    public static LendApplyCommitInput convert(LendInput lendInput) {
        LendApplyCommitInput input = new LendApplyCommitInput();
        input.setUid(lendInput.getUid());
        input.setBizSerial(lendInput.getBizSerial());
        input.setBank(StringUtils.trimToNull(lendInput.getAssetBank()));
        input.setAssetId(StringUtils.trimToNull(lendInput.getAssetProductId()));
        input.setLendAmount(lendInput.getLendAmount());
        input.setStage(lendInput.getStage());
        input.setLendCardId(StringUtils.trimToNull(lendInput.getLendCardId()));
        input.setRepayCardId(StringUtils.trimToNull(lendInput.getRepayCardId()));
        input.setLendPurpose(lendInput.getLendPurpose());
        input.setLendSource(lendInput.getLendSource());
        input.setRequestSource(lendInput.getRequestSource());
        input.setCouponId(StringUtils.trimToNull(lendInput.getCouponId()));
        input.setBizType(lendInput.getBizType());
        input.setBizTypeTag(lendInput.getBizTypeTag());
        input.setExtField(lendInput.getExtField());
        // REQ-34839 息费明细改造：透传支持路由的资金列表，供放款轮询白名单过滤
        input.setRoutableFundList(lendInput.getRoutableFundList());
        input.setMerchantNo(lendInput.getMerchantNo());
        input.setProductCd(lendInput.getProductCd());
        input.setLendType(lendInput.getLendType());
        input.setCycleInterval(lendInput.getCycleInterval());
        input.setCycleType(lendInput.getCycleType());
        input.setFundLendMode(lendInput.getFundLendMode());
        input.setSupportEquity(lendInput.getSupportEquity());
        input.setCanUseEquity(lendInput.getCanUseEquity());
        input.setHasUsedEquity(lendInput.getHasUsedEquity());
        input.setEquityProductCd(lendInput.getEquityProductCd());
        input.setEquityToken(lendInput.getEquityToken());
        input.setSceneType(lendInput.getSceneType());
        input.setLendLocationLabel(lendInput.getLendLocationLabel());
        input.setExposeEquityProductClass(lendInput.getExposeEquityProductClass());
        input.setLoanFundMode(lendInput.getLoanFundMode());
        return input;
    }

    public static LendInput convertForLendMonitor(LendApplyCommitInput lendInput) {
        return LendInput.builder()
                .uid(lendInput.getUid())
                .bizSerial(lendInput.getBizSerial())
                .assetBank(lendInput.getBank())
                .assetProductId(lendInput.getAssetId())
                .lendAmount(lendInput.getLendAmount())
                .stage(lendInput.getStage())
                .lendCardId(lendInput.getLendCardId())
                .repayCardId(lendInput.getRepayCardId())
                .lendPurpose(lendInput.getLendPurpose())
                .lendSource(lendInput.getLendSource())
                .requestSource(lendInput.getRequestSource())
                .couponId(lendInput.getCouponId())
                .bizType(lendInput.getBizType())
                .bizTypeTag(lendInput.getBizTypeTag())
                .extField(lendInput.getExtField())
                .orderType(OrderTypeEnum.NORMAL.name())
                .merchantNo(lendInput.getMerchantNo())
                .productCd(lendInput.getProductCd())
                .lendType(lendInput.getLendType())
                .build();
    }

    public static LendResult convert(LendApplyCommitInput input, LendApplyCommitOutput output) {
        CreateOrderResp createOrderResp = new CreateOrderResp();
        createOrderResp.setOrderNo(output.getStageOrderNo());

        LendResult lendResult = new LendResult();
        lendResult.setStageOrder(createOrderResp);
        lendResult.setAssetBank(input.getBank());
        lendResult.setAssetProductId(input.getAssetId());
        lendResult.setOrderNo(output.getStageOrderNo());
        lendResult.setLendResultType(output.getLendResultType());
        lendResult.setLendCardId(output.getLendCardId());
        lendResult.setAnnualFeeRate(output.getAnnualFeeRate());
        lendResult.setActualAnnualFeeRate(output.getActualAnnualFeeRate());
        lendResult.setLoanAuditStatusEnum(output.getLoanAuditStatusEnum());
        lendResult.setRefuseReason(output.getRefuseReason());
        lendResult.setRealLendAmount(output.getRealLendAmount());
        lendResult.setApplyLendAmount(output.getApplyLendAmount());
        return lendResult;
    }

    public static void normalizeLendApplyCommitOutput(LendApplyCommitOutput output) {
        if (output.getApplyStatus() == LendApplyStatus.signing) {
            output.setApplyStatus(LendApplyStatus.auditing);
            output.setLoanAuditStatusEnum(LoanAuditStatusEnum.AUDIT);
            output.setLendResultType(LendResultType.AUDITING);
        }
    }
}
