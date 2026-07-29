package cn.caijiajia.payment.domain.bo.common.paygw;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019-05-21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FundGwSendReq {

    /**
     * 每次发送必须保证唯一，可空
     */
    private String requestMsgId;

    /**
     * 接收系统ID，配置在fundGw中
     */
    @NotBlank(message = "remoteApp 不能为空")
    private String remoteApp;

    /**
     * 接收API，配置在fundGw中
     */
    @NotBlank(message = "remoteApi 不能为空")
    private String remoteApi;

    /**
     * 消息内容
     */
    @NotBlank(message = "messageBody 不能为空")
    private String messageBody;

    /**
     * API 用途描述
     */
    @NotBlank(message = "apiDesc 不能为空")
    private String apiDesc;
}
