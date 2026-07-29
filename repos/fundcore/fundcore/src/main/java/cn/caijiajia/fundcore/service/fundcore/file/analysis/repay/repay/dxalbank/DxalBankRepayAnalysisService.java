package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.dxalbank;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_2;

/**
 * Created by huangshimin on 2022-03-18.
 */
@Slf4j
@Service
@SupportBank(BankEnum.DXALBANK)
public class DxalBankRepayAnalysisService extends AbstractRepayAnalysisService {

    private static final String SPLIT_SYMBOL = "#";

    private static final String SPLIT_COMMA = ",";
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }

        List<String> stringList = Splitter.on(SPLIT_SYMBOL_2).splitToList(orderAndStage[0]);
        // 订单号
        String stageOrderNo = stringList.get(0);
        List<Integer> integerList = JSONArray.parseArray(stringList.get(1), Integer.class);
        String transLogTransSerial = stringList.get(2);

        TransLog transLog = transLogService.selectByPrimaryKey(transLogTransSerial);

        IncomeNotify incomeNotify = JSONObject.parseObject(transLog.getRespInfo(), IncomeNotify.class);

        Integer bankAmount = incomeNotify.getBankAmount();
        Integer shuheAmount = incomeNotify.getShuheAmount();

        // 订单
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        return new StringBuilder()
                // merchantOrderNo 资产方的订单号，等同于借据号，唯一标识一笔借据
                .append(order.getTransSerial()).append(SPLIT_COMMA)
                // totalTerms 借款总期次
                .append(order.getTotalStage()).append(SPLIT_COMMA)
                // currentPeriod	当前期次，如果是提前结清就传结清所在期次
                .append(transLog.getBeginStage()).append(SPLIT_COMMA)
                // totalAmount 扣款总额（小数点后保留2位，单位元）
                .append(MoneyUtil.fen2Yuan(bankAmount + shuheAmount)).append(SPLIT_COMMA)
                // bankAccount 分账给资金端的金额，即通过三方支付渠道代扣清分给银行的本息合计（小数点后保留2位，单位元）
                .append(MoneyUtil.fen2Yuan(bankAmount)).append(SPLIT_COMMA)
                // fee_type 费用类型，被分账的金额名目类型 1:融担费 2:保险费 3:仲裁费 4:服务费
                .append("1").append(SPLIT_COMMA)
                // feeOne 费用1，（小数点后保留2位，单位元）
                .append(MoneyUtil.fen2Yuan(shuheAmount)).append(SPLIT_COMMA)
                // feeTwo 费用2，（小数点后保留2位，单位元）当被分账只有一个费用时，可填0
                .append("0").append(SPLIT_COMMA)
                // repayMethod	还款类型 1:按期还款（提前还当期、按期还当期、逾期还当期）2:提前结清（提前全部结清）
                .append(integerList.size() > 1 ? 2 : 1).append(SPLIT_COMMA)
                // repayTime 扣款时间，格式：yyyy-MM-dd HH:mm:ss
                .append(DateUtils.dateToString(incomeNotify.getRepaymentDate(), DateStyle.YYYY_MM_DD_HH_MM_SS)).append(SPLIT_COMMA)
                // platform	支付平台  jingdong【京东】、baofoo【宝付】、yeepay【易宝】、sinapay【新浪】
                .append(covertPlatForm(incomeNotify.getDeductChannel())).append(SPLIT_COMMA)
                // serialNumber 支付平台流水号，支付平台扣款后返回的支付平台的流水号
                .append(incomeNotify.getThidPartSerial()).toString();
    }

    private String covertPlatForm(String deductChannel) {
        String platform;
        switch (deductChannel) {
            case "ALLINPAY":
                platform = "allinpay";
                break;
            case "LIANLIANPAY":
                platform = "lianlian";
                break;
            case "BAOFOOPAY":
                platform = "baofoo";
                break;
            case "JDPAY":
                platform = "jingdong";
                break;
            default:
                platform = "unknown";
        }
        return platform;
    }
}
