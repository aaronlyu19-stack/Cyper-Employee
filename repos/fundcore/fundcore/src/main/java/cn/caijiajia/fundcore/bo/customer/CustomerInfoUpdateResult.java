package cn.caijiajia.fundcore.bo.customer;


import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

/**
 * 客户信息更新结果对象
 *
 * 用于表示客户信息更新操作的结果。
 *
 * @author huchen
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerInfoUpdateResult implements IBaseResult {

    /**
     * 状态枚举
     */
    private StatusEnum status;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

    /**
     * 用户编号
     */
    private String memberId;

    /**
     * 授信申请号
     */
    private String creditApplyNo;
}
