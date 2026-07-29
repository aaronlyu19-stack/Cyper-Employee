package cn.caijiajia.channelcore.difference.tcfq.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;


/**
 * <pre>
 * 银行卡信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqCardInfo extends RestFulRequestBody {
    private static final long serialVersionUID = -3464699609982097485L;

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
