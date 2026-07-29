package cn.caijiajia.channelcoreapi.api.handler.bean.credit;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * @author xiayu
 * @date 2024/12/27 11:15
 */
@Getter
@Setter
@Accessors(chain = true)
public class CreditResultReq extends BaseReq {

    private static final long serialVersionUID = 3699351953742310972L;
    /**
     * 渠道进件流水号
     */
    @NotBlank(message = "渠道进件流水号不能为空")
    private String channelCreditSerial;
}
