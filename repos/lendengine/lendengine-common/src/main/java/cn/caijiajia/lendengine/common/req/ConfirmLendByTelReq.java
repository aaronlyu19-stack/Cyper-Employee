package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * @Auther: houjun
 * @Date: 2018/5/23 10:38
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmLendByTelReq {

    /**
     * 用户编号
     */
    @NotNull(message = "uid不能为空")
    private String uid;

    @NotNull(message = "bizSerial不能为空")
    private String bizSerial;
    /**
     * 业务类型
     */
    @NotNull(message = "bizType不能为空")
    @Pattern(regexp = "BALANCE_TRANSFER|CASH|HUGE_LOAN|HB_IMPREST", message = "bizType的值不支持")
    private String bizType;
    /**
     * 借款卡编号
     */
    @NotNull(message = "lendCardId不能为空")
    private String lendCardId;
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
     * 分期
     */
    @NotNull(message = "stage不能为空")
    @Min(1)
    private Integer stage;
    /**
     * 奖励返现
     */
    private Integer rewardAmount;

    private boolean isSync;

}
