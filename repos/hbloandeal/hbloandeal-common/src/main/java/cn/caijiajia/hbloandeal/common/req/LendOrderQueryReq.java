package cn.caijiajia.hbloandeal.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 借款订单查询请求参数
 *
 * @author: 黄昊
 * @date: 2025/8/14 9:45 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendOrderQueryReq {

    private String uid;

    /**
     * 查询订单场景，根据查询场景做不同的实现处理
     */
    @NotBlank(message = "场景不能为空")
    private String scene;
}
