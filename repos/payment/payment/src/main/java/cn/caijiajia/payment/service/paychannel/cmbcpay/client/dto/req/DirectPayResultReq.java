package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * @author liMingLiang
 * @date 2019-07-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DirectPayResultReq {

    /**
     * 业务流水号
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * 期望日期时间
     */
    @NotNull(message = "exceptDateTime 不能为空")
    private LocalDateTime exceptDateTime;

    /**
     * 基础配置
     */
    @Valid
    @NotNull(message = "cmbcDirectPayConfig 不能为空")
    private CmbcDirectPayConfig cmbcDirectPayConfig;
}
