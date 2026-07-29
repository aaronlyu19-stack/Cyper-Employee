package cn.caijiajia.accountingoperation.common.bo.querycard;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/8 11:40
 */
@Getter
@Setter
public class CardInfo {
    /**
     * 银行卡d
     */
    private String cardId;
    /**
     * 卡片类型
     * 储蓄卡（DEBIT）
     * 信用卡（CREDIT）
     */

    private String cardType;
    /**
     * 是否还呗默认还款卡
     * ’Y‘：默认卡
     * ’N‘：非默认卡
     */
    private String isDefaultCard;

    /**
     * 是否绑定还呗状态
     * ’Y‘：绑定
     * ’N‘：非绑定
     */
    private String isAddFunction;

    /**
     * 绑定时间
     * 格式：yyyy-MM-dd HH:mm:ss
     */
    private String bindAt;

    /**
     * 绑卡渠道
     */
    private List<String> functions;

    /**
     * 卡签约版本
     */
    private String offCrdSigAgr;

    /**
     * 卡签约时间
     */
    private String offCrdSigTim;

    /**
     * 银行名称
     */
    private String bankName;

}
