package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wangyue
 */
@Getter
@AllArgsConstructor
public enum ReconResultEnum {

    /**
     * 对账结果：一致
     */
    RECON_BALANCE("1","对账一致"),

    /**
     * 对账结果：不一致
     */
    RECON_NOT_BALANCE("0","对账不一致");

    /**
     * 码值
     */
    private final String code;

    /**
     * 描述信息
     */
    private final String msg;
}
