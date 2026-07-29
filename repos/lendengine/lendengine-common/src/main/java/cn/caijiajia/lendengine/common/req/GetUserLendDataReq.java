package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * @Auther: houjun
 * @Date: 2018/5/19 14:11
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetUserLendDataReq {


    /**
     * 用户编号
     */
    @NotNull(message = "uid不能为空")
    private String uid;
    /**
     * 业务类型
     */
    @NotNull(message = "bizType不能为空")
    @Pattern(regexp = "BALANCE_TRANSFER|CASH|HUGE_LOAN|HB_IMPREST", message = "bizType的值不支持")
    private String bizType;
    /**
     * 借款卡编号
     */
    private String lendCardId;
}
