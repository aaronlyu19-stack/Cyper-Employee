package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.njbank;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

/**
 * Created by huangshimin on 2022-07-04.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.NJBANK, supportBanks = {BankEnum.NYFBCFC, BankEnum.NJCB})
public class NjBankRepayFileService extends AbstractRepayAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;

    @Override
    public String analysis(String bank, String orderNo) {
        String[] orderAndStage = orderNo.split("#");

        // 订单号
        String stageOrderNo = orderAndStage[1];

        // 订单
        StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrderNo);
        TransLog transLog = transLogService.selectByPrimaryKey(orderAndStage[0]);
        // 灵活还款需要推送repay记录，nyfa需要推送repay income记录，njbank需要推送income记录
        if (!order.getAssetId().contains("LHHK") && TransType.REPAY.name().equals(transLog.getTransType()) && order.getFund().equals(BankEnum.NJBANK.name())) {
            return "";
        }
        if (StringUtils.isBlank(transLog.getSerialNo())) {
            return "";
        }

        RepayResult repayResult = JSONObject.parseObject(transLog.getRespInfo(), RepayResult.class);

        Map<String, String> repayExts = repayResult.getRepayExts();

        StringBuilder record = new StringBuilder().append("D|")
                .append(order.getTransSerial()).append(ReconciliationConstant.PARTITION)
                .append(transLog.getSerialNo().replace("FM", "")).append(ReconciliationConstant.PARTITION)
                .append(transLog.getSerialNo()).append(ReconciliationConstant.PARTITION)
                .append(order.getLoanReceiptNo()).append(ReconciliationConstant.PARTITION)
                .append(DateUtils.dateToString(transLog.getMerchDate(), DateStyle.YYYY_MM_DD_HH_MM_SS)).append(ReconciliationConstant.PARTITION)
                .append(transLog.getBeginStage()).append(ReconciliationConstant.PARTITION)
                .append(MoneyUtil.fen2Yuan(new BigDecimal(repayExts.get("AMOUNT")).intValue())).append(ReconciliationConstant.PARTITION)
                .append(MoneyUtil.fen2Yuan(new BigDecimal(repayExts.get("PRINCIPAL")).intValue())).append(ReconciliationConstant.PARTITION)
                .append(MoneyUtil.fen2Yuan(new BigDecimal(repayExts.get("FEE")).intValue()))
                .append(ReconciliationConstant.PARTITION)
                .append(MoneyUtil.fen2Yuan(new BigDecimal(repayExts.get("INTEREST")).intValue()))
                .append(ReconciliationConstant.PARTITION)
                .append(getCustName(order));

//        if (BankEnum.NYFBCFC.toString().equals(bank)) {
//            Map<String, JSONObject> respInfo = JSONObject.parseObject(transLog.getRespInfo(), Map.class);
//            if (MapUtil.isNotEmpty(respInfo) && respInfo.containsKey("repayExts")) {
//                JSONObject repayExtsObj = respInfo.get("repayExts");
//                record.append(ReconciliationConstant.PARTITION)
//                        .append(Optional.ofNullable(repayExtsObj).isPresent() ? (repayExtsObj.get("thidPartSerial") == null ? "" : repayExtsObj.get("thidPartSerial")) : "");
//            }
//        }
        //20230523合规改造，固定增加3个字段，清算交易编号,还款账户类型,还款账户编号
        String thidPartSerial = "";
        String repayAccountType = "";
        String repayAccountNo = "";
        //排除资方扣款和线下对公还款和排查非银行卡号还款
        if (!"OFFLINE_REPAY".equals(transLog.getDeductChannel()) && !"REPAY".equals(transLog.getTransType()) && !"ALIPAY".equals(transLog.getDeductChannel())) {
            thidPartSerial = repayResult.getThidPartSerial();
           CardVo card= obtainCardService.getCardInfo(transLog.getCardNo());
           if(card!=null){
               //开户行
               repayAccountType = card.getBankName();
           }
            repayAccountNo = transLog.getCardNo();
        }
        record.append(ReconciliationConstant.PARTITION)
                .append(thidPartSerial)
                .append(ReconciliationConstant.PARTITION)
                .append(repayAccountType)
                .append(ReconciliationConstant.PARTITION)
                .append(repayAccountNo);


        return record.toString();
    }

    private String getCustName(StageOrder stageOrder) {
        UserApplyInfoResp user = this.obtainUserInfoService.getUserInfo(stageOrder.getUid());
        return user.getName();
    }
}
