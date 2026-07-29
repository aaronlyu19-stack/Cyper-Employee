package cn.caijiajia.payment.service.cmbc.bo;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author GengZhuozhuo
 * @date 2020-02-26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CmbcPayRateLimitHandleReq {

    /**
     * {@link TransResultStatus.INIT} 代付申请
     * {@link TransResultStatus.UNKNOWN} 代付查询
     */
    @NotNull(message = "交易状态")
    private TransResultStatus transResultStatus;

    /**
     * 每次处理交易数
     */
    @NotNull(message = "limit 每次迁移记录不能为空")
    private Integer limit = 100;

}
