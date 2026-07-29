package cn.caijiajia.hbloandeal.configuration;

import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * @ClassName UserCardMsgConfig
 * @Author wangzhenbin
 * @Date 2019/3/16 2:14 PM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCardMsgConfig {

    private String creditCardMsg;

    private String debitCardMsg;

    private String onlyUseDebitCardMsg;

    private String defaultRepayCardHintMsg;

    private String hbInstitutionName;

    private String notUsersCreditCardMsg;//非本人信用卡不可用话术

    private String notUsersDebitCardMsg;//非本人储蓄卡不可用话术

    private List<String> immutableCardBanks; //不支持换绑卡的银行渠道列表

    private String enjoyPayInstitutionName;

    public String queryOnlyUseDebitCardMsg(){
        if(StringUtil.isNullOrEmpty(onlyUseDebitCardMsg)){
            return null;
        }
        if (onlyUseDebitCardMsg.contains("%s")){
            return String.format(onlyUseDebitCardMsg,DateUtil.convert2Str(new Date(new Date().getTime() + 30 * 60 * 1000),"HH:mm"));
        }
        return onlyUseDebitCardMsg;
    }
}
