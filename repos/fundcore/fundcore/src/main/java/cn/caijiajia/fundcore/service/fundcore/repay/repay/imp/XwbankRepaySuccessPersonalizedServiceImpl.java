package cn.caijiajia.fundcore.service.fundcore.repay.repay.imp;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.SplitAmountConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.repay.IFundStandardRepaySuccessPersonalizedService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

/**
 * @author liuchenglong
 * @date 2022/07/07/11:42
 */
@Slf4j
@Service
@SupportBank(BankEnum.XWBANK)
public class XwbankRepaySuccessPersonalizedServiceImpl implements IFundStandardRepaySuccessPersonalizedService {

    @Override
    public String assembleExtraParam(String bizSerial, StagePlan stagePlan,
                                     Integer repayTotal, BigDecimal subtractAmount,
                                     StagePlanStatusEnum stagePlanStatusEnum,
                                     RepayTransBo repayTransBo) {
        JSONObject dataJson = repayTransBo.getDataJson();
        Boolean isOffRepay = dataJson.getBoolean("isOffRepay");
        if (Objects.equals(isOffRepay, Boolean.TRUE)) {
            // 线下不设置拓展参数
            return null;
        }
        RepayTrialResp repayTrialResp = repayTransBo.getRepayTrialResp();
        if (Objects.isNull(repayTrialResp)) {
            log.info("新网银行设置拓展参数失败，试算数据为空，bizSerial:{}", bizSerial);
            return "";
        }
        Map<String, Object> extraParam = repayTrialResp.getExtraParam();
        if (MapUtils.isEmpty(extraParam)) {
            log.info("新网银行设置拓展参数失败，保费数据为空，bizSerial:{}", bizSerial);
            return "";
        }
        Boolean principalInterestRecharge = (Boolean) extraParam.get("principalInterestRecharge");
        if (Objects.equals(principalInterestRecharge, Boolean.TRUE)) {
            // 本息回灌
            return setIfPrincipalInterestRecharge(repayTrialResp.getTrialAmount().intValue(), extraParam);
        }
        // 新网返回的平台担保费
        int platformGuaranteeFeeAmnt = (int) extraParam.get("platformGuaranteeFeeAmnt");
        // 新网返回的逾期担保费
        int overGuaranteeFeeAmnt = (int) extraParam.get("overGuaranteeFeeAmnt");
        // 保费
        int premium = platformGuaranteeFeeAmnt + overGuaranteeFeeAmnt;
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(SplitAmountConstant.BANK_AMOUNT, repayTrialResp.getTrialAmount().intValue() - premium);
        jsonObject.put(SplitAmountConstant.SHUHE_AMOUNT, premium);
        return jsonObject.toJSONString();
    }

    private static String setIfPrincipalInterestRecharge(int trialAmount, Map<String, Object> extraParam) {
        // 融担费
        int platformGuaranteeFeeAmnt = (int) extraParam.get("platformGuaranteeFeeAmntPIR");
        // 融担罚费
        int overGuaranteeFeeAmnt = (int) extraParam.get("overGuaranteeFeeAmntPIR");
        // 保费
        int premium = platformGuaranteeFeeAmnt + overGuaranteeFeeAmnt;
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(SplitAmountConstant.BANK_AMOUNT, trialAmount);
        jsonObject.put(SplitAmountConstant.SHUHE_AMOUNT, premium);
        return jsonObject.toJSONString();
    }
}
