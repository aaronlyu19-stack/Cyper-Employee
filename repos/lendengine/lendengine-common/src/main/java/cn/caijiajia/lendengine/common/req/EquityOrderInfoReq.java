package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 权益订单信息查询参数
 *
 * @author: 黄昊
 * @date: 2025/8/13 3:37 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EquityOrderInfoReq {

    @NotBlank(message = "用户ID不能为空")
    private String uid;
}
