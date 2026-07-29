package cn.caijiajia.loancore.dal.dao.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

/**
 * @description: FixRepayTimeDo
 * @author: zfl
 * @create: 2025-10-13 17:48
 **/
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FixRepayTimeDo{
    /**
     * 用户uid
     */
    private String uid;

    /**
     * 流水号
     */
    private String adjustId;

    /**
     * 用户uid
     */
    private Date transTime;
}
