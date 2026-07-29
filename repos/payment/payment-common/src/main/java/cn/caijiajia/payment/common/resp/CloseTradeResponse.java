package cn.caijiajia.payment.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 关单请求响应
 *
 * @date 2021-09-30 10:03
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CloseTradeResponse {

    /**
     * 关单结果
     */
    private String closeTradeResult;

    /**
     * code
     */
    private String code;

    /**
     * 描述
     */
    private String message;

    /**
     * 渠道方返回code，非必返回
     */
    private String thirdPartyCode;

    /**
     * 渠道方返回message，非必返回
     */
    private String thirdPartyMessage;

}
