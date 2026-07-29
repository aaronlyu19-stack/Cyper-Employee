package cn.caijiajia.channelcore.difference.liantong.entity.webvo.userinfo;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiantongQueryUserInfoResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 18501538437814289L;

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer overflowPayment=0;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer creditAmount;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer usedAmount;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer frozenAmount=0;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer availableAmount;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer startLoanAmount;
    private String effectiveDate;
    private String expireDate;
    private String status;//  授信状态 F 失效 S 有效
    private String accountStatus;//  1.正常  2.冻结 3.注销
    private String interestRate;
    private String interestType;
    private String comInterestRate;
    private String comInterestType;

}
