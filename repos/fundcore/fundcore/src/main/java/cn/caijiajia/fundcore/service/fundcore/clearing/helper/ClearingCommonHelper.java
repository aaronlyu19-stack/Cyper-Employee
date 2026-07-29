package cn.caijiajia.fundcore.service.fundcore.clearing.helper;

import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.constant.ClearingConstant;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

import static cn.caijiajia.productconfig.common.constant.ComponentsEnum.AMC_FEE;

/**
 * 二清 助手 定义通用的辅助类
 */
public class ClearingCommonHelper {

    public static ClearingExtraComponentBo getClearingExtraComponentBo(String extraComponent) {
        ClearingExtraComponentBo clearingExtraComponentBo = new ClearingExtraComponentBo();
        if (StringUtils.isNotEmpty(extraComponent)) {
            clearingExtraComponentBo = JSON.toJavaObject(JSONObject.parseObject(extraComponent), ClearingExtraComponentBo.class);
        }
        return clearingExtraComponentBo;
    }

    public static String lockKey(String bank, String stageOrderNo) {
        return String.format(ClearingConstant.CLEARING_REPAY_LOCK_PREFIX, bank, stageOrderNo);
    }

    /**
     * 根据资方返回的分期还款计划，将应还、已还、未还的AMC资产管理费赋值到 extraComponent 对象中
     * @param extraComponentBo repay_plan表的extraComponent对象
     * @param assetPlan 资方返回的分期还款计划
     */
    public static void calculateAndSetExtraComponentAmcServiceFee(ClearingExtraComponentBo extraComponentBo, RepayPlanStoreResult.RepayPlan assetPlan) {
        if (assetPlan == null || extraComponentBo == null) {
            return;
        }
        BankStagePlanBo.BalanceItem dueAmcServiceFeeItem = findFirstAmcServiceFeeItem(assetPlan.getComponents());
        BankStagePlanBo.BalanceItem repaidAmcServiceFeeItem = findFirstAmcServiceFeeItem(assetPlan.getRealComponents());
        BankStagePlanBo.BalanceItem unpaidAmcServiceFeeItem = findFirstAmcServiceFeeItem(assetPlan.getOweComponents());
        extraComponentBo.setDueAmcServiceFee(dueAmcServiceFeeItem == null ? null : dueAmcServiceFeeItem.getAmount());
        extraComponentBo.setRepaidAmcServiceFee(repaidAmcServiceFeeItem == null ? null : repaidAmcServiceFeeItem.getAmount());
        extraComponentBo.setUnpaidAmcServiceFee(unpaidAmcServiceFeeItem == null ? null : unpaidAmcServiceFeeItem.getAmount());
    }

    /**
     * 从分期还款计划成分细节列表中获取AMC资产管理费科目
     * 返回第一个匹配中的对象，如未匹配中则返回null
     * @param componentList 分期还款计划成分细节列表
     * @return BankStagePlanBo.BalanceItem
     */
    public static BankStagePlanBo.BalanceItem findFirstAmcServiceFeeItem(List<BankStagePlanBo.BalanceItem> componentList) {
        if (componentList == null || componentList.isEmpty()) {
            return null;
        }
        return componentList.stream().filter(balanceItem -> AMC_FEE.name().equals(balanceItem.getType())).findFirst().orElse(null);
    }
}
