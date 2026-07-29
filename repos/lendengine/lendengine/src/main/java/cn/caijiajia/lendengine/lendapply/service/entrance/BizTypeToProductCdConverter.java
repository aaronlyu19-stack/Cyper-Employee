package cn.caijiajia.lendengine.lendapply.service.entrance;

import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loanutil.enums.ProductEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

import static cn.caijiajia.lendengine.common.constant.LendSourceCode.HB_DS;

/**
 * @author limingliang
 */
@Slf4j
public class BizTypeToProductCdConverter {

    @SuppressWarnings("java:S2386")
    public static final List<String> PRODUCT_SUPER_LIST = Lists.newArrayList(
            ProductEnum.BALANCE_TRANSFER_SUPER.name(),
            ProductEnum.CASH_SUPER.name()
    );
    private static final String PRODUCT_BALANCE_TRANSFER_ANY_REPAY = "BALANCE_TRANSFER_ANY_REPAY";
    private static final String PRODUCT_BALANCE_TRANSFER_FREE_REPAY = "BALANCE_TRANSFER_FREE_REPAY";
    private static final String PRODUCT_BALANCE_TRANSFER = "BALANCE_TRANSFER";
    private static final String PRODUCT_CASH_ANY_REPAY = "CASH_ANY_REPAY";
    private static final String PRODUCT_CASH_FREE_REPAY = "CASH_FREE_REPAY";
    private static final String PRODUCT_CASH = "CASH";
    private static final String PRODUCT_DS_CASH = "DS_CASH";

    private static final String PRODUCT_BUSINESS_LOAN_FREE_REPAY = "BUSINESS_LOAN_FREE_REPAY";
    private static final String PRODUCT_BUSINESS_LOAN = "BUSINESS_LOAN";
    private static final String PRODUCT_DS_BUSINESS_LOAN = "DS_BALANCE_TRANSFER";
    private static final String PRODUCT_DS_HUGE_LOAN_FREE_REPAY = "DS_HUGE_LOAN_FREE_REPAY";
    private static final String PRODUCT_DS_HUGE_LOAN = "DS_HUGE_LOAN";

    private BizTypeToProductCdConverter() {
    }

    public static String calcProductCd(String productCd, BizTypeCode bizType, String product, String bizTypeTag, String lendSourceCode, BfLendApplyFlowEntranceEnum flowEntrance) {
        if (flowEntrance == BfLendApplyFlowEntranceEnum.LIGHT_ASSET) {
            return null;
        }
        return calcProductCd(productCd, bizType, product, bizTypeTag, LendSourceService.transferToAlias(lendSourceCode));
    }

    public static String switchForFreeRepay(String productCd) {
        if (StringUtils.isBlank(productCd)) {
            return productCd;
        }
        switch (productCd) {
            case PRODUCT_BALANCE_TRANSFER:
                return PRODUCT_BALANCE_TRANSFER_FREE_REPAY;
            case PRODUCT_CASH:
                return PRODUCT_CASH_FREE_REPAY;
            case PRODUCT_DS_HUGE_LOAN:
                return PRODUCT_DS_HUGE_LOAN_FREE_REPAY;
            case PRODUCT_BUSINESS_LOAN:
                return PRODUCT_BUSINESS_LOAN_FREE_REPAY;
            default:
                return productCd;
        }
    }

    public static String switchForAnyRepay(String productCd) {
        if (StringUtils.isBlank(productCd)) {
            return productCd;
        }
        switch (productCd) {
            case PRODUCT_BALANCE_TRANSFER:
            case PRODUCT_BALANCE_TRANSFER_ANY_REPAY:
                return PRODUCT_BALANCE_TRANSFER_ANY_REPAY;
            case PRODUCT_CASH:
            case PRODUCT_CASH_ANY_REPAY:
                return PRODUCT_CASH_ANY_REPAY;
            default:
                return productCd;
        }
    }

    public static String switchForPlanRepay(String productCd) {
        if (StringUtils.isBlank(productCd)) {
            return productCd;
        }
        switch (productCd) {
            case PRODUCT_BALANCE_TRANSFER:
            case PRODUCT_BALANCE_TRANSFER_ANY_REPAY:
            case PRODUCT_BALANCE_TRANSFER_FREE_REPAY:
                return PRODUCT_BALANCE_TRANSFER;
            case PRODUCT_CASH:
            case PRODUCT_CASH_ANY_REPAY:
            case PRODUCT_CASH_FREE_REPAY:
                return PRODUCT_CASH;
            default:
                return productCd;
        }
    }

    public static String calcProductCd(String productCd, BizTypeCode bizType, String product, String bizTypeTag, String lendSource) {
        if (StringUtils.isNotBlank(productCd)) {
            return productCd;
        }
        if (HB_DS.name().equals(LendSourceService.transferToAlias(lendSource))) {
            switch (bizType) {
                case CASH:
                    return PRODUCT_DS_CASH;
                case HUGE_LOAN:
                    return PRODUCT_DS_HUGE_LOAN;
                case BALANCE_TRANSFER:
                    return PRODUCT_DS_BUSINESS_LOAN;
                default:
            }
        }
        return calcProductCd(productCd, bizType, product, bizTypeTag);
    }

    /**
     * {@code http://wiki.caijj.net/pages/viewpage.action?pageId=130061816}
     * <br/>
     * 注：不支持轻资产，新增支持白条、STORE_PAY「商城」
     */
    public static String calcProductCd(String productCd, BizTypeCode bizType, String product, String bizTypeTag) {
        if (StringUtils.isNotBlank(productCd)) {
            return productCd;
        }

        switch (bizType) {
            case API_ASSET:
                return ProductEnum.API_ASSET_SELF.name();
            case FLASH_PAY:
            case ECOM_PAY:
            case FLASH_PAY_EMPLOYEE:
                return bizType.name();
            default:
        }

        if (StringUtils.isNotBlank(product) && PRODUCT_SUPER_LIST.contains(product)) {
            return product;
        }

        if (StringUtils.isNotBlank(bizTypeTag) && BizTypeTagCode.hasRepayAnyTag(bizTypeTag)) {
            switch (bizType) {
                case BALANCE_TRANSFER:
                    return PRODUCT_BALANCE_TRANSFER_ANY_REPAY;
                case CASH:
                    return PRODUCT_CASH_ANY_REPAY;
                default:
                    LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.CONVERT_TO_PRODUCT_CD_ERROR.getMsg(), bizType, bizTypeTag));
                    throw ExceptionUtils.newClientException(ErrorRspCode.CONVERT_TO_PRODUCT_CD_ERROR);
            }
        }

        if (StringUtils.isNotBlank(bizTypeTag) && BizTypeTagCode.hasFreeRepayTag(bizTypeTag)) {
            switch (bizType) {
                case BALANCE_TRANSFER:
                    return PRODUCT_BALANCE_TRANSFER_FREE_REPAY;
                case CASH:
                    return PRODUCT_CASH_FREE_REPAY;
                case HUGE_LOAN:
                    return PRODUCT_DS_HUGE_LOAN_FREE_REPAY;
                case BUSINESS_LOAN:
                    return PRODUCT_BUSINESS_LOAN_FREE_REPAY;
                default:
                    LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.CONVERT_TO_PRODUCT_CD_ERROR.getMsg(), bizType, bizTypeTag));
                    throw ExceptionUtils.newClientException(ErrorRspCode.CONVERT_TO_PRODUCT_CD_ERROR);
            }
        }

        switch (bizType) {
            case HUGE_LOAN:
            case HUGE_LOAN_OFFLINE:
            case HB_IMPREST:
            case BUSINESS_LOAN:
            case BALANCE_TRANSFER:
            case CASH:
            case TRIAL_FUND:
                return bizType.name();
            case CREDIT_TRANSACTION:
                return ProductEnum.CT_NET_EASE.name();
            case ENJOY_PAY:
                return ProductEnum.STORE_PAY.name();
            default:
        }

        LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.CONVERT_TO_PRODUCT_CD_ERROR.getMsg(), bizType));
        throw ExceptionUtils.newClientException(ErrorRspCode.CONVERT_TO_PRODUCT_CD_ERROR);
    }
}
