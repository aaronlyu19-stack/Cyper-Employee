package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2018/8/12
 * @description
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendGetCouponListReq extends LendBaseReq {
    /**
     * 借款金额
     */
    @NotNull(message = "lendAmount不能为null")
    private Integer lendAmount;
    /**
     * 分期
     */
    @NotNull(message = "stage不能为null")
    private Integer stage;
    /**
     * 放款方
     */
    private String assetBank;
    /**
     * 放款方产品
     */
    private String assetProductId;
}
