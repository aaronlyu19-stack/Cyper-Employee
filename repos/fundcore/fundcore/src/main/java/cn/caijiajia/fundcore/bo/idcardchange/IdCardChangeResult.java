package cn.caijiajia.fundcore.bo.idcardchange;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

/**
 * 用户证件变更结果
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IdCardChangeResult implements IBaseResult {
    /**
     * 处理状态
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
