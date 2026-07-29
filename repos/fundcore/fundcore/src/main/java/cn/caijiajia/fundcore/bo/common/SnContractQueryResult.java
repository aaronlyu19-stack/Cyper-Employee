package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SnContractQueryResult implements IBaseResult {
    /**
     * 授信申请成功与否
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
     * 牵头方出资比例
     */
    private String leaderFundsRatio;

    /**
     * 资金方出资比例
     */
    private String funderRatio;

    /**
     * 牵头行
     */
    private String leaderFundName;

    /**
     * 资金方
     */
    private String funderName;

    /**
     * 年利率（不含担保费）
     */
    private String yrate;
}
