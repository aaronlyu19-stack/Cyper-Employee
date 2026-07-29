package cn.caijiajia.accountingoperation.common.bo.querycard;

import lombok.Getter;
import lombok.Setter;

/**
 * @Author: Xia Yu
 * @Description: 扣款信息
 * @Date:Create: in 2024/4/8 17:48
 */

@Getter
@Setter
public class DeductInfo {
    /**
     * 扣款编号
     */
    private String bizserial;

    /**
     * 资金方ID(账期可不填)
     */
    private String bank;

    /**
     * 资金包ID(账期可不填)
     */
    private String assertId;

    /**
     * 扣款金额
     */
    private Integer payAmount;

    /**
     * API/HB渠道
     */
    private String channel;

    /**
     * 扣款序号
     */
    private String serialNo;

}
