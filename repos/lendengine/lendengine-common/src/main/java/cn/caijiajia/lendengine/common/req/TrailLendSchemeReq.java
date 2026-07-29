package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @Auther: houjun
 * @Date: 2018/5/23 10:23
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrailLendSchemeReq {

    /**
     * 用户编号
     */
    @NotNull(message = "uid不能为null")
    private String uid;
    /**
     * 业务类型
     */
    @NotNull(message = "bizType不能为null")
    private String bizType;
    /**
     * 借款卡编号
     */
    private String lendCardId;
    /**
     * 放款银行
     */
    private String assetBank;
    /**
     * 放款产品
     */
    private String assetProductId;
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
     * 奖励返现
     */
    private Integer rewardAmount;
}
