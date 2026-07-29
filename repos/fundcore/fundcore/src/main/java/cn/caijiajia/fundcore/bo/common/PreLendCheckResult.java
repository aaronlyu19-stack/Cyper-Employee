package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreLendCheckResult implements IBaseResult {

    /**
     * 额度支用是否受理成功
     */
    private StatusEnum status;

    /**
     * 错误消息
     */
    private String retMsg;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 是否允许准入
     */
    private Boolean allowed;

    /**
     * 禁申期截止时间 yyyy-MM-dd
     */
    private String banApplyDate;

    /**
     * 扩展参数
     */
    private Map<String, String> extParam;

    /**
     * 拒绝原因码
     */
    private String refuseCode;

    /**
     * 拒绝原因描述
     */
    private String refuseDesc;

    /**
     * 年利率
     */
    private BigDecimal yearRate;

    /**
     * 账户状态
     */
    private String accountStatus;
}
