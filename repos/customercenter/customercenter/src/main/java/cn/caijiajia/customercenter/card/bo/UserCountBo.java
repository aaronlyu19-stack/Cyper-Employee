package cn.caijiajia.customercenter.card.bo;

import lombok.Data;

/**
 * 查询注销/正常用户数量汇总
 *
 * @author 黄昊
 * @date 2024/11/28 8:00 PM
 */
@Data
public class UserCountBo {

    /**
     * 注销用户数
     */
    private Integer closedCount = 0;

    /**
     * 正常用户数
     */
    private Integer normalCount = 0;
}
