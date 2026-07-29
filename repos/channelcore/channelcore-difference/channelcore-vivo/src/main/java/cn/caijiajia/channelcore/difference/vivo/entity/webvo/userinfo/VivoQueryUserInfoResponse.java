package cn.caijiajia.channelcore.difference.vivo.entity.webvo.userinfo;

import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoQueryUserInfoResponse {

    private String dayInterest;

    private String monthInterest;

    private String yearInterest;

    private String dayInsuranceRate;

    private String monthInsuranceRate;

    private String yearInsuranceRate;

    private String limitType;

    /**
     * 1：逾期
     * 2：正常
     * 3：已注销
     * 4：是否可以重新授信申请(账户过期且结清或者账户销户都可以重新授信申请)
     * 5：账户临时冻结
     * 6：账户永久冻结
     * 7：用户在其他渠道已逾期
     * */
    private Integer accountStatus;

    private Integer repaymentDateType;

    private List<String> repaymentDateList;

    private String billDay;

    private LimitInfo limitInfo;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LimitInfo {

        /**
         *  1：正常
         *  2：失效
         *  3：冻结
         */
        private String limitStatus;

        @JSONField(serializeUsing = MoneyParser.class)
        private Integer totalLimit;

        @JSONField(serializeUsing = MoneyParser.class)
        private Integer remainLimit;

        private String limitType;

        private String expireDate;

        private String updateDate;

    }


}
