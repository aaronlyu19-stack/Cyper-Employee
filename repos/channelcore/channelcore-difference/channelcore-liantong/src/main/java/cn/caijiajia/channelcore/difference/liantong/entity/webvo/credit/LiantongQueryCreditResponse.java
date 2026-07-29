package cn.caijiajia.channelcore.difference.liantong.entity.webvo.credit;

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
public class LiantongQueryCreditResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1263646126009563623L;
    private String hzfCreditNo;//合作方授信流水号

    private String status;//  授信状态 F 失败 S 成功 M 处理中

    private String resultMsg;//结果描述

    private String resultCode;//错误编码(线下约定)

    private String creditTime;//授信成功/失败时间

    private UserLimitInfo userLimitInfo;//用户额度信息

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserLimitInfo {
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer creditAmount;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer usedAmount;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer frozenAmount;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer availableAmount;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer startLoanAmount;

        private String effectiveDate;

        private String expireDate;

        private String interestRate;

        private String interestType;

        private String hzfCreditNo;

    }


}
