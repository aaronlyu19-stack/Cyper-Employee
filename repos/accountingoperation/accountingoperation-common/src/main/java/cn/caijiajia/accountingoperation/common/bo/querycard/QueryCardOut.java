package cn.caijiajia.accountingoperation.common.bo.querycard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 卡信息
 *
 * @author GengZhuozhuo
 * @date 2019-04-23
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryCardOut {

    /**
     * 卡Id
     */
    private String cardId;

    /**
     * 卡代码
     */
    private String bankCode;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 卡号（脱敏）
     */
    private String cardNo;

    /**
     * 短卡号(卡号后四位)
     */
    private String shortCardNo;

    /**
     * 是否默认卡
     */
    private Boolean isDefault;

}

