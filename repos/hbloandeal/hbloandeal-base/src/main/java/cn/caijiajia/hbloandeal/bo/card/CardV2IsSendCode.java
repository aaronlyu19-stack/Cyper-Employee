package cn.caijiajia.hbloandeal.bo.card;

import cn.caijiajia.productbase.common.constant.VCodeChannelEnum;
import lombok.*;

/**
 * Created by luzhenyu on 2018/04/17
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardV2IsSendCode {

    /** 是否发送验证码，true 发送 **/
    private Boolean needSendCode;

    /** 验证码的token **/
    private String seqNo;

    /** 验证码发送渠道 **/
    private VCodeChannelEnum channel;

    /** 手机号 **/
    private  String mobile;

    /** 话术 **/
    private String tip;
}
