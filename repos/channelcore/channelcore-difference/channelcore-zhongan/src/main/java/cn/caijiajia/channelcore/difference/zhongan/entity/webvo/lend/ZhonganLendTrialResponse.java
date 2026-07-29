package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.lend;

import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganLendTrialResponse {
    private static final long serialVersionUID = 4957366828605301968L;
    private Long trialDate;
    private String interestRate;
    private String interestType;
    private String policyRate;
    private String policyRateType;
    private String insuranceType;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer totalAmount;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer totalPrincipal;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer totalInterest;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer totalCharge;
    private String fundCode;
    private String fundName;
    private List<Installment> installmentList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Installment {
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer principal;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer interest;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer charge;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer amount;
        private String agreedRepayDate;
        private String latestRepayDate;
        private Integer installmentNo;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer freePrincipal;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer freeInterest;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer freeCharge;
    }
}
