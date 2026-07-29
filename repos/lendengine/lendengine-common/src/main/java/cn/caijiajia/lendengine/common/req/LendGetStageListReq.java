package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendGetStageListReq extends LendBaseReq {
    /**
     * 放款方
     */
    private String assetBank;
    /**
     * 放款方产品
     */
    private String assetProductId;
    /**
     * 借款金额
     */
    @NotNull(message = "lendAmount不能为空")
    private Integer lendAmount;

    /**
     * 借款账户类型(BT,TT_CREDITED,TT_NO_CREDIT)
     * 借款获取用户数据返回值中获取
     */
    @NotNull(message = "lendAccountType不能为null")
    private String lendAccountType;

    private String token;

}
