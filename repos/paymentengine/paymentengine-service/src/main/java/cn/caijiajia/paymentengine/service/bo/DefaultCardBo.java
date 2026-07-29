package cn.caijiajia.paymentengine.service.bo;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import lombok.*;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/08/15 14:04
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DefaultCardBo {

    /**
     * 渠道
     */
    private Function cardChannel;

    /**
     * 业务类型
     */
    private BusinessTypeEnum busiType;

    /**
     * 资方
     */
    private BankEnum assetBank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 发卡行
     */
    private String cardBankName;

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 银行卡ID
     */
    private String cardId;
}
