package cn.caijiajia.channelcore.openapi.entity.nwd;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 你我贷绑卡签约响应类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/13
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NwdSigningCardResponse implements Serializable, cn.caijiajia.channelcore.facade.Response {

    private static final long serialVersionUID = -1581124086379690494L;
    /**
     * 绑卡状态,
     * 0.成功；（真正的绑卡成功）
     * 1.绑卡中；（绑卡处理中，没有绑卡结果）
     * 2.失败；
     * 3.未签；
     * 4.等待签约（已完成当前绑卡，继续需要绑卡时返回）
     */
    private Integer status;
    /**
     * 失败原因：
     * 1.绑卡失败，短信验证码错误；
     * 2.绑卡失败，银行卡格式有误；
     * 3.绑卡失败，预留手机号和签约行预留手机号不一致；
     * 4.绑卡失败，签约人证件到期；
     * 5.短信验证码发送过于频繁，请稍后再试
     * 6.卡号无效或卡状态异常;
     * 7.绑卡失败，其它原因；
     */
    private String desc;
    /**
     * 签约号
     */
    private String signNo;
    /**
     * true: 仍需短信验证码，
     * false：无需短信验证码，
     */
    private Boolean needSms;

    /**
     * 是否支持换绑卡,
     * 0不支持（默认），
     * 1支持
     */
    private Integer repBindingCard = 0;
}
