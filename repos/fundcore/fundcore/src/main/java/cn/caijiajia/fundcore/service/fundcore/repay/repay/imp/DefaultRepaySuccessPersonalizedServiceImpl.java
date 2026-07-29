package cn.caijiajia.fundcore.service.fundcore.repay.repay.imp;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.SplitAmountConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.repay.IFundStandardRepaySuccessPersonalizedService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum.PAY_OFF;

/**
 * @author liuchenglong
 * @date 2022/07/07/11:42
 */
@Service
public class DefaultRepaySuccessPersonalizedServiceImpl implements IFundStandardRepaySuccessPersonalizedService {

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private Configs configs;

    private static final String IS_SAVE_SETTLE_FEE = "isSaveSettleFee";

    @Override
    public String assembleExtraParam(String bizSerial, StagePlan stagePlan,
                                     Integer repayTotal, BigDecimal subtractAmount,
                                     StagePlanStatusEnum stagePlanStatusEnum,
                                     RepayTransBo repayTransBo) {
        // 资方扣款，纪录拓展参数
        TransLog transLogByBizSerial = transLogService.findTransLogByBizSerial(bizSerial);
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        boolean isSaveSettleFee =  checkBankIsSetExtParam(bank, transLogByBizSerial);

        // 判断是否线下入账
        boolean isIncomeNotify = repayTransBo.getDataJson().getBooleanValue("isIncomeNotify");
        // 联合贷线下入账，无需更新结算流水。只有线上扣款需要
        if (BooleanUtils.isTrue(repayTransBo.getJointLoan()) && !isIncomeNotify) {
            isSaveSettleFee = true;
        }
        if (Objects.equals(stagePlanStatusEnum, PAY_OFF) && isSaveSettleFee) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(SplitAmountConstant.BANK_AMOUNT, subtractAmount.intValue());
            int shuheAmount = repayTotal == null ? 0 : repayTotal - subtractAmount.intValue();
            if (Objects.equals(bank, BankEnum.SNBANK.name())) {
                shuheAmount = Math.max(shuheAmount, 0);
            }
            if (BankEnum.FMBANK.name().equals(bank) && repayTransBo.getRepayReq() != null && repayTransBo.getRepayReq().getExt() != null && "DOCKING".equals(repayTransBo.getRepayReq().getExt().get("deductChannel"))) {
                //富民线上
                jsonObject.put(SplitAmountConstant.SHUHE_AMOUNT, 0);
            } else if (BankEnum.FMBANK.name().equals(bank)) {
                jsonObject.put(SplitAmountConstant.SHUHE_AMOUNT, 0);
                jsonObject.put(SplitAmountConstant.BANK_AMOUNT,0);
            }

            jsonObject.put(SplitAmountConstant.SHUHE_AMOUNT, shuheAmount);
            return jsonObject.toJSONString();
        }
        return "";
    }

    private boolean checkBankIsSetExtParam(String bank, TransLog transLog) {
        if (transLog == null) {
            return false;
        }
        Map<String, Object> bankProperties = configs.getBankProperties().get(bank);
        if (bankProperties != null && bankProperties.containsKey(IS_SAVE_SETTLE_FEE)) {
            return true;
        }

        return Objects.equals(bank, transLog.getDeductChannel());
    }
}
