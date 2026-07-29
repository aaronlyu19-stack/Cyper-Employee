package cn.caijiajia.customercenter.card.bo;

import lombok.Data;

/**
 * 卡号对应注销用户数/正常用户数
 *
 * @author 黄昊
 * @date 2024/11/28 8:03 PM
 */
@Data
public class CardUidCountBo {

    /**
     * 卡号
     */
    private String cardNo;
    /**
     * 注销用户数
     */
    private Integer closedCount = 0;
    /**
     * 正常用户数
     */
    private Integer normalCount = 0;

}
