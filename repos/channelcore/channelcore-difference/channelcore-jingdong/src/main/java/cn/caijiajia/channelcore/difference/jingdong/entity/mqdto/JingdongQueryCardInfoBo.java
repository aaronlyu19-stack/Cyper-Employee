package cn.caijiajia.channelcore.difference.jingdong.entity.mqdto;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import lombok.*;

/**
 * 京东银行卡查询
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongQueryCardInfoBo extends JingdongRequestBody {

    private static final long serialVersionUID = 4295805139293366965L;

    //用户ID
    private String userId;

    //提现单号
    private String paymentNo;

}
