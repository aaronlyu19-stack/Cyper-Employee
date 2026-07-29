package cn.caijiajia.channelcore.openapi.entity.nwd;

import lombok.*;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;

/**
 * 你我贷已绑定的还款银行卡
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NwdRepayCard implements Serializable {

    private static final long serialVersionUID = -6700873657362504539L;
    /**
     * 卡的唯一识别号
     */
    private String cardId;
    /**
     * 银行名称
     */
    private String bankName;
    /**
     * 卡号后四位
     */
    private String cardNo;
    /**
     * 银行名称+卡号后四位
     */
    private String bankNameAndCardNo;
    /**
     * 银行编号
     */
    private String bankCode;

    public String getBankNameAndCardNo(){
        if(StringUtils.isNotBlank(bankName) && StringUtils.isNotBlank(cardNo)){
            return bankName + StringUtils.substring(cardNo,cardNo.length() - 4);
        }
        return bankName;
    }
}
