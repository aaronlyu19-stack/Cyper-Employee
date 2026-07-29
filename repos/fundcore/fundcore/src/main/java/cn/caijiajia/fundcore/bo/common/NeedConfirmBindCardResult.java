package cn.caijiajia.fundcore.bo.common;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class NeedConfirmBindCardResult {
    /**
     * 是否需要绑卡
     */
    private boolean needConfirmBindCard;

    /**
     * 返回码
     */
    private String retCode;

    /**
     * 返回描述
     */
    private String retMsg;
}
