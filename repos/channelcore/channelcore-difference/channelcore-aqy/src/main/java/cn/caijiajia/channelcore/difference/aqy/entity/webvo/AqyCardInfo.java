package cn.caijiajia.channelcore.difference.aqy.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;


/**
 * 银行卡信息
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyCardInfo extends RestFulRequestBody {

    private static final long serialVersionUID = 698356173478937146L;

    /**
     * 银行卡卡号
     */
    private String cardNo;
    /**
     * 银行卡银行预留手机号
     */
    private String userMobile;
    /**
     * 银行卡用户姓名
     */
    private String userName;
    /**
     * 银行卡用户身份证号
     */
    private String idNumber;
}
