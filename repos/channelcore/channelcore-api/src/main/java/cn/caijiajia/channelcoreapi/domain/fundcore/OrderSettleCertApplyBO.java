package cn.caijiajia.channelcoreapi.domain.fundcore;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 订单结清证明申请业务对象
 *
 * @author liuchenglong
 * @date 2025-09-01 10:57
 */
@Data
@Accessors(chain = true)
public class OrderSettleCertApplyBO {

    /**
     * 资方
     */
    @NotBlank(message = "资方不能为空")
    private String bank;

    /**
     * 结清证明查询订单号
     */
    private String queryOrderNo;

    /**
     * 结清证明申请订单号
     */
    private List<String> applyOrderNoList;

    /**
     * 邮箱
     */
    private String email;
}
