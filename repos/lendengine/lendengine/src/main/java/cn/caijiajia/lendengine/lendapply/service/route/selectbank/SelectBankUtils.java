package cn.caijiajia.lendengine.lendapply.service.route.selectbank;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.SimpleBankInfo;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loanutil.enums.ProductEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.function.Function;

/**
 * @author limingliang
 */
@Slf4j
public class SelectBankUtils {

    private SelectBankUtils() {
    }

    public static String lendFailedBankListStrV1(List<? extends SimpleBankInfo> simpleBankInfoList) {
        return lendFailedBankListStr(simpleBankInfoList, SelectBankUtils::concatBankAssetIdV1);
    }

    public static String lendFailedBankListStrV3(List<? extends SimpleBankInfo> simpleBankInfoList) {
        return lendFailedBankListStr(simpleBankInfoList, SelectBankUtils::concatBankAssetIdV3);
    }

    /**
     * 资方重路由前，资方路由数据更新
     * <p>
     * 主要工作：
     * 1. 将活跃资方放入失败资方列表
     * 2. 活跃资方清空
     */
    public static void updateRouteBankForReselectBankPrepare(LendApplyBo.BankRoute bankRoute) {
        LendApplyBo.BankRoute.RouteBankInfo bankInfo = bankRoute.getBankInfo();
        if (bankInfo == null) {
            return;
        }
        if (bankInfo.getBank() == null || bankInfo.getAssetId() == null) {
            LELog.warn(log, null, () -> LogPayLoad.of("活跃资方信息有误，未能完成资方路由信息更新", bankRoute));
        } else {
            bankRoute.getLendFailedBankList().add(bankInfo);
        }
        bankRoute.setBankInfo(null);
    }

    private static String lendFailedBankListStr(List<? extends SimpleBankInfo> simpleBankInfoList, Function<SimpleBankInfo, String> concatFunction) {
        if (CollectionUtils.isEmpty(simpleBankInfoList)) {
            return null;
        }
        StringJoiner joiner = new StringJoiner(",");
        simpleBankInfoList.forEach(item -> joiner.add(concatFunction.apply(item)));
        return joiner.toString();
    }

    private static String concatBankAssetIdV1(SimpleBankInfo simpleBankInfo) {
        return simpleBankInfo.getBank() + "," + simpleBankInfo.getAssetId();
    }

    private static String concatBankAssetIdV3(SimpleBankInfo simpleBankInfo) {
        return simpleBankInfo.getBank() + "-" + simpleBankInfo.getAssetId();
    }

    public static ProductEnum safetyCalcDcpProduct(BizTypeCode bizType) {
        return calcDcpProduct(bizType).orElseThrow(() -> ExceptionUtils.newClientException(ErrorRspCode.PRODUCT_CONFIG_NOT_FOUND, bizType));
    }

    public static Optional<ProductEnum> calcDcpProduct(BizTypeCode bizType) {
        if (BizTypeCode.ECOM_PAY == bizType) {
            return Optional.of(ProductEnum.ECOM_PAY);
        }
        if (BizTypeCode.FLASH_PAY == bizType) {
            return Optional.of(ProductEnum.FLASH_PAY);
        }
        if (BizTypeCode.FLASH_PAY_EMPLOYEE == bizType) {
            return Optional.of(ProductEnum.FLASH_PAY_EMPLOYEE);
        }
        return Optional.empty();
    }
}
