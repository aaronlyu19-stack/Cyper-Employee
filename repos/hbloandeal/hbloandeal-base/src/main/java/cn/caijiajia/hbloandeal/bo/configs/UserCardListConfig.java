package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCardListConfig {

    private String creditCardMsg;

    private String debitCardMsg;

    private String defaultRepayCardHintMsg;

    private String hbInstitutionName;

    private String notUsersCreditCardMsg;//非本人信用卡不可用话术

    private String notUsersDebitCardMsg;//非本人储蓄卡不可用话术

    private String unSupportDebitCardMsg;//非本人储蓄卡不可用话术

    private String retryAuthAbleMsg;//重新认证话术

    private List<String> immutableCardBanks; //不支持换绑卡的银行渠道列表

    private String enjoyPayInstitutionName;

    private String hugeLoanOfflineInstitutionName;

    /**
     * 未实名未申请用户卡列表提示
     */
    private String notRealUserNotApplyTips;

    /**
     * 未实名未申请用户卡列表引导链接
     */
    private String notRealUserNotApplyUrl;

    /**
     * 未实名审核中用户卡列表提示
     */
    private String notRealUserAuditingTips;

    /**
     * 未实名用户卡列表兜底话术
     */
    private String notRealDefaultTips;

    /**
     * 未实名兜底卡列表引导链接
     */
    private String notRealUserDefaultUrl;


}
