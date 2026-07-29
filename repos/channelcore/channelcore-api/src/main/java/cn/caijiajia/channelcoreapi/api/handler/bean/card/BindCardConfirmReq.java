package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * 绑卡签约申请请求
 *
 * @author 黄士民
 * @date 2025/1/18 18:03
 */
@Getter
@Setter
@Accessors(chain = true)
public class BindCardConfirmReq extends BaseReq {

    private static final long serialVersionUID = -1432603326906443581L;
    /**
     * 绑卡流水号
     */
    private String channelBindCardSerial;

    /**
     * 绑卡短信流水号，可不传，从数据库获取
     */
    private String transSerial;

    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String verifyCode;

    /**
     * 借款订单号
     * 借款二次绑卡场景时需要触发借款提交可传
     */
    private String channelLoanId;

    /**
     * 还款流水号
     * 还款二次绑卡场景时需要触发还款提交可传
     */
    private String channelRepaySerial;

}
