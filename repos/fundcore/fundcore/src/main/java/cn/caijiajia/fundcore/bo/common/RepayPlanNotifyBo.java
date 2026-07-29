package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * RepayPlanNotifyBo
 * @author wwy
 * @since 2025/12/11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayPlanNotifyBo implements IBaseResult {

    private String bizSerial;

    private String loanReceiptNo;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

    /**
     * 结果
     */
    private StatusEnum status;
}
