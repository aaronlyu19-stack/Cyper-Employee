package cn.caijiajia.loancore.dal.dao.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 修复逾期天数
 * @description: FixOverdueDaysDo
 * @author: zfl
 * @create: 2025-10-23 11:06
 **/
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FixOverdueDaysDo {
    /**
     * 用户uid
     */
    private String uid;

    /**
     * 订单号
     */
    private String billNo;
}
