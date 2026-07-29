package cn.caijiajia.fundcore.service.fundcore.file.analysis.lend.detail.mucfc;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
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
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 招联放款文件生成
 *
 * @Author huxueqiang
 * @Date 2019-08-22 16:38
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.MUCFC)
public class MucfcFileAnalysisService extends AbstractLendDetailAnalysisService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;

    // 借款用途
    private static final Map<String, String> LOAN_PURPOSE = new HashMap<>();

    static {
        LOAN_PURPOSE.put("1", "U04"); //装修
        LOAN_PURPOSE.put("2", "U06"); //婚庆
        LOAN_PURPOSE.put("3", "U03"); //旅游
        LOAN_PURPOSE.put("4", "U04"); //教育
        LOAN_PURPOSE.put("5", "U08"); //租房
        LOAN_PURPOSE.put("6", "U11"); //汽车周边
        LOAN_PURPOSE.put("7", "U02"); // 手机数码
        LOAN_PURPOSE.put("8", "U10");  //医疗
    }

    /**
     * 根据订单号生成文件内容
     *
     * @param bank    用于区分资方，之后配置不同脚本
     * @param orderNo
     * @return
     */
    @Override
    public String analysis(String bank, String orderNo) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);

        String uid = order.getUid();
        String transRefno = orderNo; //同订单号
        String fundSeqNo = orderNo; //同订单号
        String channelCode = "3HBEAPP"; //渠道码
        String transStatus = "03"; //交易状态，03：处理成功 05：退票处理
        String merchantNo = "41120002"; //商户号
        String subMerchantNo = ""; //子商户号
        String productCode = "XJZD001"; //产品码
        String transBusiType = "XJXHLL"; //交易业务类型，用来匹配额度类型
        String loanUse = LOAN_PURPOSE.get("") != null ? LOAN_PURPOSE.get("") : "U11";; //贷款用途
        String businessDate = new SimpleDateFormat("yyyyMMdd").format(order.getBizDate()); //业务日期，格式yyyyMMdd,例如:20180913送过来的数据都是20180912
        String putoutTime = new SimpleDateFormat("yyyyMMddHHmmss").format(order.getBizDate()); //放款时间，格式：yyyyMMddHHmmss
        String currency = "156"; //币种，156（人民币）
        String putoutAmt = new BigDecimal(order.getAmount()).divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP).toPlainString(); //放款金额（单位：元，两位小数）
        String startDate = new SimpleDateFormat("yyyyMMdd").format(order.getBizDate()); //贷款起息日，格式：yyyyMMdd
        List<StagePlan> stagePlan = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        // 末期
        StagePlan lastPlan = stagePlan.stream()
                .filter(plan -> plan.getStageNo() == order.getTotalStage())
                .findFirst()
                .get();
        // 借款结束日期
        String maturityDate = new SimpleDateFormat("yyyyMMdd").format(lastPlan.getRepayDate()); //贷款到期日期，格式：yyyyMMdd
        String totalInstallCnt = String.valueOf(order.getTotalStage()); //贷款总期次数，整数，例如分期12期：12
        String repayMode = "PS001"; //还款方式，等额本息：PS001
        String graceDay = "3"; //宽限期天数，整数
        String loanType = "I"; //贷款类型，I：利率，F：费率
        String dayRate = new BigDecimal(configs.getFundInterestRate().get(bank)).divide(BigDecimal.valueOf(100)).divide(new BigDecimal("360"), 6, RoundingMode.HALF_UP).toPlainString(); //贷款日利率，保留6位小数
        String fineRate = "0.000000"; //罚息日利率，保留6位小数
        String feeRate = new BigDecimal(configs.getFundInterestRate().get(bank)).divide(BigDecimal.valueOf(100)).divide(new BigDecimal("12"), 6, RoundingMode.HALF_UP).toPlainString();; //分期费率，保留6位小数
        String applyNo = orderNo; //授信申请单号
        String applyTime = new SimpleDateFormat("yyyyMMddHHmmss").format(order.getCreatedAt()); //申请放款时间，格式：yyyyMMddHHmmss
        UserApplyInfoResp resp = obtainUserInfoService.getUserInfo(uid);
        String name = resp.getName(); //客户真实姓名
        String certType = ""; //证件类型
        String certNo = ""; //客户证件号码，身份证统一为18位，尾数为X的为X大写
        String cardType = ""; //放款帐号类型，101：银行借记卡；102：支付宝；
        String bankName = ""; //放款银行行名
        String receiveBankCode = ""; //收款人开户行码
        String receiveBankCardNo = ""; //收款人账号
        String receiveCustName = ""; //收款人户名
        String transType = "D00"; //交易业务类型，用来匹配交易类型（现金、消费）取现交易：D00，消费交易：T00

        StringBuilder sBuilder = new StringBuilder()
                .append(uid).append("|")
                .append(orderNo).append("|")
                .append(transRefno).append("|")
                .append(fundSeqNo).append("|")
                .append(channelCode).append("|")
                .append(transStatus).append("|")
                .append(merchantNo).append("|")
                .append(subMerchantNo).append("|")
                .append(productCode).append("|")
                .append(transBusiType).append("|")
                .append(loanUse).append("|")
                .append(businessDate).append("|")
                .append(putoutTime).append("|")
                .append(currency).append("|")
                .append(putoutAmt).append("|")
                .append(startDate).append("|")
                .append(maturityDate).append("|")
                .append(totalInstallCnt).append("|")
                .append(repayMode).append("|")
                .append(graceDay).append("|")
                .append(loanType).append("|")
                .append(dayRate).append("|")
                .append(fineRate).append("|")
                .append(feeRate).append("|")
                .append(applyNo).append("|")
                .append(applyTime).append("|")
                .append(name).append("|")
                .append(certType).append("|")
                .append(certNo).append("|")
                .append(cardType).append("|")
                .append(bankName).append("|")
                .append(receiveBankCode).append("|")
                .append(receiveBankCardNo).append("|")
                .append(receiveCustName).append("|")
                .append(transType)
                ;
        return sBuilder.toString();
    }

}
