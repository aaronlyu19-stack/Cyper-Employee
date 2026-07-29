package cn.caijiajia.fundcore.infrustracture.mq.info;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 轻资产订单结清消息
 *
 * @author Zack
 * @since 2020-07-21
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderPayOff {

    @NotBlank
    private String orderNo;

    @NotBlank
    private String bank;

    @NotBlank
    private String orderStatus;

}
