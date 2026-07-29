package cn.caijiajia.fundcore.job.buyback.njbank;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.job.buyback.AbstractBuyBackFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Created by huangshimin on 2022-08-11.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.NJBANK, supportBanks = {BankEnum.NYFBCFC, BankEnum.NJCB})
public class NjBankBuyBackFileAnalysisService extends AbstractBuyBackFileAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Override
    public String analysis(String bank, String orderNo) {
        // 订单
        StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);

        TransLog transLog = transLogService.findSuccessTransLogWithBLOBsByOrderNo(orderNo, TransType.BUY_BACK.name());

        RepayResult repayResult = JSONObject.parseObject(transLog.getRespInfo(), RepayResult.class);

        Map<String, String> repayExts = repayResult.getRepayExts();

        StringBuilder sb= new StringBuilder().append("D|")
                .append(order.getTransSerial()).append(ReconciliationConstant.PARTITION);
        if (BankEnum.NYFBCFC.name().equals(bank)) {
            sb.append(transLog.getSerialNo()).append(ReconciliationConstant.PARTITION);
        } else {
            sb.append(transLog.getSerialNo().substring(2)).append(ReconciliationConstant.PARTITION);
        }
         return sb.append(repayResult.getRepaymentNo()).append(ReconciliationConstant.PARTITION)
                .append(order.getLoanReceiptNo()).append(ReconciliationConstant.PARTITION)
                .append(DateUtils.dateToString(transLog.getUpdatedAt(), DateStyle.YYYY_MM_DD_HH_MM_SS)).append(ReconciliationConstant.PARTITION)
                .append(transLog.getBeginStage()).append(ReconciliationConstant.PARTITION)
                .append(MoneyUtil.fen2Yuan(new BigDecimal(repayExts.get("AMOUNT")).intValue())).append(ReconciliationConstant.PARTITION)
                .append(MoneyUtil.fen2Yuan(new BigDecimal(repayExts.get("PRINCIPAL")).intValue())).append(ReconciliationConstant.PARTITION)
                .append(MoneyUtil.fen2Yuan(new BigDecimal(repayExts.get("FEE")).intValue()))
                .append(ReconciliationConstant.PARTITION)
                .append(MoneyUtil.fen2Yuan(new BigDecimal(repayExts.get("INTEREST")).intValue()))
                .append(ReconciliationConstant.PARTITION)
                .append(getCustName(order)).toString();
    }

    private String getCustName(StageOrder stageOrder) {
        UserApplyInfoResp user = this.obtainUserInfoService.getUserInfo(stageOrder.getUid());
        return user.getName();
    }
}
