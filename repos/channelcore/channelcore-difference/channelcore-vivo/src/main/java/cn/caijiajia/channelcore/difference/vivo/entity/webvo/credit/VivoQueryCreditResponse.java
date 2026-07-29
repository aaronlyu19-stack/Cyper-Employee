package cn.caijiajia.channelcore.difference.vivo.entity.webvo.credit;

import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoQueryCreditResponse {
    private static final long serialVersionUID = 1263646126009563623L;
    private String creditRefNo;//合作方申请案件编号

    private String openId;//合作方用户id

    private String partnerCreditRefNo;//合作方申请案件编号

    private String partnerOpenId;//合作方用户id

    private Map<String, String> partnerContractMap;//合作方合同号Map

    private LoanUserInfo loanUserInfo;//用户信息

    private String partnerBusinessTime;//业务时间

    private String status;//  授信状态

    private RefuseDetail refuseDetail;//失败或拒绝详情

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoanUserInfo {

        private String dayInterest;

        private String monthInterest;

        private String yearInterest;

        private String dayInsuranceRate;

        private String monthInsuranceRate;

        private String yearInsuranceRate;

        private String limitType;

        private Integer accountStatus;

        private Integer repaymentDateType;

        private List<String> repaymentDateList;

        private String billDay;

        private LimitInfo limitInfo;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LimitInfo {

        private String limitStatus;

        @JSONField(serializeUsing = MoneyParser.class)
        private Integer totalLimit;

        @JSONField(serializeUsing = MoneyParser.class)
        private Integer remainLimit;

        private String limitType;

        private String expireDate;

        private String updateDate;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefuseDetail {

        private String refuseCode;

        private String refuseMsg;

        private String ifReApply;

        private String reApplyDate;

        private String ifRework;

        private List<String> reworkList;

    }

}
