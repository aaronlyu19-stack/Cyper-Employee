package cn.caijiajia.fundcore.bo.callback;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 绑卡确认申请结果
 *
 * @author 吕义光
 * @date 2022-4-28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BindCardNotifyResult implements IBaseResult {
    /**
     * 结果
     */
    private StatusEnum status;

    /**
     * 绑卡确认申请流水
     */
    private String transSerialNo;
    /**
     * 授信申请编号
     */
    private String creditNo;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

}
