package cn.caijiajia.hbloandeal.repay.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 逾期订单合并还款信息查询req
 *
 * @author hh～～
 * @date 2024-02-22 15:06
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OverDueOrderMergeRepayInfoReq {

    private String uid;
    /**
     * 订单号
     */
    @NotBlank(message = "orderNo is not blank")
    private String orderNo;

    /**
     * 页面展示的可点击的该笔订单逾期分期的分期号
     */
    @NotEmpty(message = "stagePlanNos is not empty")
    private List<String> stagePlanNos;

}
