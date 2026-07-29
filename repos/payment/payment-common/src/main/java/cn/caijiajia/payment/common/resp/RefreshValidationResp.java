package cn.caijiajia.payment.common.resp;

import cn.caijiajia.payment.common.constant.ValidationResultStatus;
import lombok.*;

/**
 * 更新交易响应
 *
 * @author: wuqingwu
 * @create: 2025/04/15 13:47
 */

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefreshValidationResp {

    /**
     * 处理状态
     * SUCCESS("成功"), FAILED("失败")
     */
    private String status;
    /**
     * 错误码
     */
    private Integer code;
    /**
     * 错误描述
     */
    private String message;
}
