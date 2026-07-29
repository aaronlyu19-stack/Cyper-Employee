package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditRepayResult {
    /**
     * 还款成功与否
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
     * 授信失败原因
     */
    private String reason;

    /**
     * 用户ID
     */
    private String uid;
    /**
     * 资方
     */
    private String bank;

    /**
     * 流水号
     */
    private String applyNo;


}
