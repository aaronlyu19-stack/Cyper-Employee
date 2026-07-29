package cn.caijiajia.payment.service.creditcardrepay.bo.common;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-01-16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserBaseOutput {
    /**
     * 状态
     */
    private TransResultStatus status;
    /**
     * 响应编码
     */
    private String respCode;
    /**
     * 响应描述
     */
    private String respMsg;
}
