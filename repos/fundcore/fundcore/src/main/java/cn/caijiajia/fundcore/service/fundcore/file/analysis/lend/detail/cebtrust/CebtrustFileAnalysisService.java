package cn.caijiajia.fundcore.service.fundcore.file.analysis.lend.detail.cebtrust;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.lend.detail.AbstractLendDetailAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 光大信托放款文件生成
 *
 * @Author wangjingyuan
 * @Date 2019-08-14 16:38
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.CEBTRUST)
public class CebtrustFileAnalysisService extends AbstractLendDetailAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Override
    public String analysis(String bank, String orderNo) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(order.getUid()).bank(order.getFund())
                .assetId(order.getAssetId()).build());
        String loanNo = order.getTransSerial();
        String fundSeqNo = order.getLoanReceiptNo();
        String prodCode = order.getAssetId();
        String uid = order.getUid();
        UserApplyInfoResp resp = obtainUserInfoService.getUserInfo(uid);
        String name = resp.getName();
        String certType = "1";
        String certNo = resp.getIdentificationNo();
        String loanStatus = "1";
        String lonaUse = "1";
        String userArea = "1";
        String applyDate = DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD_HH_MM_SS);
        String encashDate = DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD_HH_MM_SS);
        String currency = "CNY";
        String encashAmt = Integer.toString(order.getAmount());
        String startDate = DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD);
        String endDate = DateUtils.dateToString(new DateTime(order.getBizDate()).plusMonths(order.getTotalStage()).toDate(), DateStyle.YYYYMMDD);
        String totalTerms = Integer.toString(order.getTotalStage());
        String repayMode = "1";
        String graceDay = "3";
        String rateType = "F";
        String dayRate = order.getInterestRate().divide(new BigDecimal("365"), 6, RoundingMode.HALF_UP).toPlainString();
        String prinRepayFrequency = "03";
        String intRepayFrequency = "03";
        String guaranteeType = "D";
        String creditNo = creditInfo.getCreditNo();
        String encashAcctType = "01";
        String encashAcctNo = order.getLendCardNo();
        String repayAcctType = "01";
        String repayAcctNo = order.getLendCardNo();
        String applyNo = order.getTransSerial();
        StringBuilder sBuilder = new StringBuilder()
                .append(loanNo).append(",")
                .append(fundSeqNo).append(",")
                .append(prodCode).append(",")
                .append(name).append(",")
                .append(certType).append(",")
                .append(certNo).append(",")
                .append(loanStatus).append(",")
                .append(lonaUse).append(",")
                .append(userArea).append(",")
                .append(applyDate).append(",")
                .append(encashDate).append(",")
                .append(currency).append(",")
                .append(encashAmt).append(",")
                .append(startDate).append(",")
                .append(endDate).append(",")
                .append(totalTerms).append(",")
                .append(repayMode).append(",")
                .append(graceDay).append(",")
                .append(rateType).append(",")
                .append(dayRate).append(",")
                .append(prinRepayFrequency).append(",")
                .append(intRepayFrequency).append(",")
                .append(guaranteeType).append(",")
                .append(creditNo).append(",")
                .append(encashAcctType).append(",")
                .append(encashAcctNo).append(",")
                .append(repayAcctType).append(",")
                .append(repayAcctNo).append(",")
                .append(applyNo);
        return sBuilder.toString();
    }


}
