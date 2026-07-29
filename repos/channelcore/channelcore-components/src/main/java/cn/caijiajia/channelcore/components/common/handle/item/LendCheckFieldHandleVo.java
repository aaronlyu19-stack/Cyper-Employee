package cn.caijiajia.channelcore.components.common.handle.item;

import cn.caijiajia.channelcore.enums.RejectReasonEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * 绑卡签约字段映射
 *
 * @author wangtaotao
 */
@Getter
@Setter
public class LendCheckFieldHandleVo {

    /**
     * 外部用户ID
     */
    private String userId;
    /**
     * 是否可借
     **/
    private Boolean canLoan;
    /**
     * 拒绝枚举
     **/
    private RejectReasonEnum reason;
    /**
     * 绑卡id
     **/
    private String bankCardId;
}
