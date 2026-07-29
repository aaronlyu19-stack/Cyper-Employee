package cn.caijiajia.payment.domain.bo.common.event;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * 构建支付宝app支付event参数
 *
 * @date 2021-09-22 10:55
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlipayAppUserPayResultEventInput {

    /**
     * payment_trans.orderNo
     */
    @NotBlank(message = "orderNo")
    private String orderNo;

    @NotBlank(message = "bizSerial")
    private String bizSerial;

    private EntityTypeEnum entityTypeEnum;
    /**
     * event 执行时间，延迟多长
     */
    private Integer nextHandleTimeDelayTime;

}
