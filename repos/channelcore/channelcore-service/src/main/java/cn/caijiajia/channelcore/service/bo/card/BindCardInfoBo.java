package cn.caijiajia.channelcore.service.bo.card;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 绑卡业务BO
 * @author shaowei.duan
 * @date 2025/7/8
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class BindCardInfoBo {
    /**
     * 验证是否支持银行卡
     */
    private boolean verifySupport;
    /**
     * 错误描述
     */
    private String msg;
    /**
     * 银行卡号
     */
    private String cardNo;
    /**
     * 资产银行
     */
    private String assetBank;
    /**
     * 资产ID
     */
    private String assetId;
}
