package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.TransType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 关单请求
 *
 * @date 2021-09-30 10:03
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CloseTradeRequest {

    /**
     * 交易申请流水号
     */
    @NotBlank(message = "bizSerial")
    private String bizSerial;

    /**
     * 业务类型
     */
    @NotNull(message = "transType")
    private TransType transType;

}
