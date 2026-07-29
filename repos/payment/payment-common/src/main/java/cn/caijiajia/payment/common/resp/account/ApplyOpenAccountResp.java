package cn.caijiajia.payment.common.resp.account;

import io.swagger.annotations.ApiModel;
import lombok.*;

/**
 * 开户申请响应
 *
 * @author: wuqingwu
 * @create: 2025/05/07 16:59
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "申请开户响应")
public class ApplyOpenAccountResp {
    /**
     * 开户结果
     */
    private String accountStatus;

    /**
     * 工单号
     */
    private String workOrderNo;
}
