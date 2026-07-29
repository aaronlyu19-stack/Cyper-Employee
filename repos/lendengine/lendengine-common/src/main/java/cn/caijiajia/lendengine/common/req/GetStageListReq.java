package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetStageListReq {
    /**
     * 用户id
     */
    @NotNull(message = "uid不能为空")
    private String uid;
    /**
     * 放款方
     */
    private String assetBank;
    /**
     * 放款产品
     */
    private String assetProductId;
    /**
     * 借款金额
     */
    @NotNull(message = "lendAmount不能为空")
    @Min(1)
    private Integer lendAmount;
    /**
     * 业务类型
     */
    @NotNull(message = "bizType不能为空")
    @Pattern(regexp = "BALANCE_TRANSFER|CASH|HUGE_LOAN|HB_IMPREST", message = "bizType的值不支持")
    private String bizType;

}
