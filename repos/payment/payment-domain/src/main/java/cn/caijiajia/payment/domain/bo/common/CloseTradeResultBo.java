package cn.caijiajia.payment.domain.bo.common;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 代扣关单结果
 *
 * @date 2021-09-29 15:24
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CloseTradeResultBo {

    /**
     * 关单结果
     */
    private TransResultStatus transResultStatus;

    /**
     * code
     */
    private String code;

    /**
     * 描述
     */
    private String message;

    /**
     * 渠道方返回code
     */
    private String thirdPartyCode;

    /**
     * 渠道方返回message
     */
    private String thirdPartyMessage;

}
