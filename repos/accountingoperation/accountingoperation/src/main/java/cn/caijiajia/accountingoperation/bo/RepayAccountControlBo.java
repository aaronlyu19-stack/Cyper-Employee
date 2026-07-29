package cn.caijiajia.accountingoperation.bo;

import lombok.Data;

import java.util.Date;

/**
 * @author maxinyu
 * @description: 非指定账户入金管控
 * 他人代还控制
 * @date 2023-04-24 16:29
 */
@Data
public class RepayAccountControlBo {

    /**
     * 入金账户
     */
    private String account;

    /**
     * 有效期
     */
    private Date effectDate;

}
