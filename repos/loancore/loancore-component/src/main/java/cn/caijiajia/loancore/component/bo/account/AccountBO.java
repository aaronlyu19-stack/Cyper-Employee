package cn.caijiajia.loancore.component.bo.account;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/18 2:50 PM
 */
@Getter
@Setter
@ToString
public class AccountBO {

    /**
     * 用户id
     */
    private String uid;
    /**
     * 客户号
     */
    private String customerNo;
    /**
     * 产品
     */
    private String productCd;
    /**
     * 资方
     */
    private String assetId;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 默认期数
     */
    private Integer defaultTerm;
}
