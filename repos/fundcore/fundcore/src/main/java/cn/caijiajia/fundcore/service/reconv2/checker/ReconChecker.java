package cn.caijiajia.fundcore.service.reconv2.checker;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.configuration.RepayReconConfig;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.enums.ReconFileType;
import cn.caijiajia.fundrecon.enums.RepayActualType;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * @author MJC
 * @create 2022/7/28
 * @desc 对账文件 检查器
 **/
@Slf4j
@Component
public class ReconChecker {

    @Autowired
    private RepayReconConfig repayReconConfig;


    public static boolean checkPlanEnd(RepayPlanItemBo origRepayPlan) {
        boolean allRepay = ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == origRepayPlan.getFundStatus();
        boolean notUnpaid = origRepayPlan.getUnpaidTotalAmount() == 0;
        boolean haveActualLabel = StringUtils.isNotBlank(origRepayPlan.getActualLabel());
        boolean haveLastActualRepaidDate = StringUtils.isNotBlank(origRepayPlan.getLastActualRepaidDate());
        if (allRepay && notUnpaid && haveActualLabel && haveLastActualRepaidDate) {
            return true;
        }
        return false;
    }

    public static boolean checkPlanEnd(SubRepayPlanItemBo origSubRepayPlan) {
        boolean allRepay = ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == origSubRepayPlan.getFundStatus();
        boolean notUnpaid = origSubRepayPlan.getUnpaidTotalAmount() == 0;
        boolean haveActualLabel = StringUtils.isNotBlank(origSubRepayPlan.getActualLabel());
        boolean haveLastActualRepaidDate = StringUtils.isNotBlank(origSubRepayPlan.getLastActualRepaidDate());
        if (allRepay && notUnpaid && haveActualLabel && haveLastActualRepaidDate) {
            return true;
        }
        return false;
    }



    /**
     * 校验资方对账的金额成分依赖translog
     */
    private static final String AMOUNT_ITEM_DEPEND_TRANS_LOG = "AMOUNT_ITEM_DEPEND_TRANS_LOG";

    public boolean dependTransLog(String actualType) {
        if (repayReconConfig.getReconCheckRule().containsKey(AMOUNT_ITEM_DEPEND_TRANS_LOG)) {
            JSONObject jsonObject = repayReconConfig.getReconCheckRule().getOrDefault(AMOUNT_ITEM_DEPEND_TRANS_LOG,new JSONObject());
            return jsonObject.containsKey(DbKeyThreadlocalStore.getBankThreadLocal()) && jsonObject.getString(DbKeyThreadlocalStore.getBankThreadLocal()).contains(actualType);
        }
        return false;
    }


    /**
     * 校验资方对账是否允许有金额容差
     */
    private static final String REPAY_CHECK_TOLERANCE_AMT_DIF = "REPAY_CHECK_TOLERANCE_AMT_DIF";

    private static final String BANK_ALL_MATCH = "*";

    public boolean overToleranceDif(Integer leftAmount, Integer rightAmount) {
        Integer toleranceAvl = 10;
        if (repayReconConfig.getReconCheckRule().containsKey(REPAY_CHECK_TOLERANCE_AMT_DIF)) {
            toleranceAvl = Optional.ofNullable(repayReconConfig.getReconCheckRule().get(REPAY_CHECK_TOLERANCE_AMT_DIF).getInteger(DbKeyThreadlocalStore.getBankThreadLocal())).orElse(toleranceAvl);
        }
        return Math.abs(leftAmount.intValue() - rightAmount) > toleranceAvl;
    }

    public boolean overToleranceSupport(Integer leftAmount, Integer rightAmount) {
        if (leftAmount == null || rightAmount == null) {
            return false;
        }
        if (repayReconConfig.getReconCheckRule().containsKey(REPAY_CHECK_TOLERANCE_AMT_DIF)) {
            Integer toleranceAmt = Optional.ofNullable(repayReconConfig.getReconCheckRule().get(REPAY_CHECK_TOLERANCE_AMT_DIF).getInteger(DbKeyThreadlocalStore.getBankThreadLocal())).orElse(0);

            int absAmount = Math.abs(leftAmount - rightAmount);
            return toleranceAmt > 0 && absAmount < toleranceAmt;
        }
        return false;
    }

    public static boolean ifRepay(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        return ReconFileType.REPAY.equals(context.getReconType()) && (StringUtils.isBlank(reconBo.getActualType()) || RepayActualType.BENEFIT.name().equals(reconBo.getActualType()));
    }


    /**
     * 校验是否进行还款对账校验
     */
    private static final String REPAY_RECON_VERIFY_RE_PUSH = "REPAY_RECON_VERIFY_RE_PUSH";
    /**
     * 校验是否针对assetid进行校验
     */
    private static final String REPAY_RECON_VERIFY_ASSET = "REPAY_RECON_VERIFY_ASSET";


    /**
     * 规则 配置资方 值为1 只落diflog  ，值为2 ，补发回调通知
     * @return
     */
    public boolean reconVerify(String assetId) {
        try {
            if (repayReconConfig.getReconCheckRule().containsKey(REPAY_RECON_VERIFY_RE_PUSH)) {
                JSONObject reconVerifyRule = repayReconConfig.getReconCheckRule().get(REPAY_RECON_VERIFY_RE_PUSH);
                Integer rule = Optional.ofNullable(reconVerifyRule.getInteger(DbKeyThreadlocalStore.getBankThreadLocal())).orElse(0);
                boolean result = rule > 0;
                if (result && reconVerifyRule.containsKey(REPAY_RECON_VERIFY_ASSET)) {
                    JSONObject jsonObject = reconVerifyRule.getJSONObject(REPAY_RECON_VERIFY_ASSET);
                    if (jsonObject.containsKey(DbKeyThreadlocalStore.getBankThreadLocal())) {
                        return jsonObject.getJSONArray(DbKeyThreadlocalStore.getBankThreadLocal()).contains(assetId);
                    }

                }
                return result;
            }
            return false;
        } catch (Exception e) {
            log.warn("ReconChecker.reconVerify，异常,{},{}", DbKeyThreadlocalStore.getBankThreadLocal(), assetId, e);
            return false;
        }
    }

    public boolean reconVerify2RePush() {
        if (repayReconConfig.getReconCheckRule().containsKey(REPAY_RECON_VERIFY_RE_PUSH)) {
            Integer rule = Optional.ofNullable(repayReconConfig.getReconCheckRule().get(REPAY_RECON_VERIFY_RE_PUSH).getInteger(DbKeyThreadlocalStore.getBankThreadLocal())).orElse(0);
            return rule > 1;
        }
        return false;
    }

    /**
     * 仅落库，不做数据更新
     *
     * @param assetId
     * @param actualType
     * @param bank
     * @return
     */
    public boolean skipUpdateData(String assetId, String actualType, String bank) {
        return repayReconConfig.getSkipUpdateDataAssetIdList().contains(assetId) ||
                repayReconConfig.getSkipUpdateDataAssetIdList().contains(getBankAllMatch(bank)) ||
                repayReconConfig.getSkipUpdateDataAssetIdList().contains(String.join("_", assetId, actualType));
    }

    /**
     * 流水需要累加的资方
     *
     * @return
     */
    public boolean needAccum(String assetId, String bank) {
        boolean contains = repayReconConfig.getRepayReconNeedAccumAssetId().contains(assetId)
                || repayReconConfig.getRepayReconNeedAccumAssetId().contains(getBankAllMatch(bank));
        return contains;
    }

    private String getBankAllMatch(String bank) {
        return bank + BANK_ALL_MATCH;
    }

    /**
     * 需要合并交易的资方
     *
     * @param bank
     * @return
     */
    public boolean needMergeTrans(String bank) {
        return repayReconConfig.getRepayReconMergeRepayTransBank().contains(bank);
    }

}
