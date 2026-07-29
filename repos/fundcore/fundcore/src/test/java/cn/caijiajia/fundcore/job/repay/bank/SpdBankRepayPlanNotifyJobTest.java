package cn.caijiajia.fundcore.job.repay.bank;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.RepayExtParamConstant;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class SpdBankRepayPlanNotifyJobTest extends BaseTest {

    @Autowired
    private SpdBankRepayPlanNotifyJob spdBankRepayPlanNotifyJob;

    @Autowired
    private SpdBankPaymentFileJob spdBankPaymentFileJob;

    @Autowired
    private SpdBankRepayNotifyJob spdBankRepayNotifyJob;

    @Test
    public void sendRepayNotify() {

    }

    public static void main(String[] args) {
        RepayTransBo repayTransBo = new RepayTransBo();
        repayTransBo.setOrderNo("CH202211221114664");
        repayTransBo.setRepayApplyNo("SPR20221124000256848");
        repayTransBo.setStageNoList(Arrays.asList(1,2,3,4,5,6));
        Map<String, String> repayExtParam = new HashMap<>();
        repayExtParam.put(RepayExtParamConstant.SDP_TRIAL_FLAG, TransCodeEnum.REPAY_TRIAL.name());
        repayTransBo.setRepayExtParam(repayExtParam);
        repayTransBo.setBank(BankEnum.SPDBANK.name());
        RepayResult successResult = new RepayResult();
        successResult.setRepayTime(DateUtils.stringToDate("2022-11-24", DateStyle.YYYY_MM_DD));
        repayTransBo.setRepayResult(successResult);
        RepayTrialResp repayTrialResp = new RepayTrialResp();
        repayTrialResp.setTrialAmount(new BigDecimal("50017"));
        repayTrialResp.setPrincipal(new BigDecimal("50000"));
        repayTrialResp.setInterest(new BigDecimal("17"));
        repayTrialResp.setAdvanceRepayFee(BigDecimal.ONE);
        repayTransBo.setRepayTrialResp(repayTrialResp);
        repayTransBo.setIsMargin(false);
        System.out.println(JSON.toJSONString(repayTransBo));
    }

//
//    @Test
//    public void testExecute() {
//        JSONObject jsonObject = new JSONObject();
//        jsonObject.put("s3Bucket", "lattebank-bankgateway-sit");
//        jsonObject.put("s3Path", "/Reconciliation_SPDBANK/repayplan/%s");
//        jsonObject.put("fileDate", "20221114");
//        spdBankRepayPlanNotifyJob.execute(jsonObject.toJSONString());
//
//    }
//
//    @Test
//    public void testExecute2() {
//        spdBankPaymentFileJob.execute(null);
//
//    }
}
