package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 授信结果
 *
 * @Author wangjingyuan
 * @Date 2019-11-01 16:25
 * @Version 1.0
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditAccountResult implements IBaseResult {

    /**
     * 查询状态
     */
    private StatusEnum status;

    /**
     * 返回码
     */
    private String retCode;

    /**
     * 返回消息
     */
    private String retMsg;

    /**
     * 授信额度（分）
     */
    private Integer creditLimitAmount;

    /**
     * 授信可用额度（分）
     */
    private Integer creditAvailableAmount;

    /**
     * 授信截止日期
     */
    private Date creditEndDt;

    /**
     * 年利率（0.10）
     */
    private BigDecimal rate;

    /***
     * 用户状态
     * 0新户
     * 1老户
     */
    private String userType;


    /***
     *账户状态：0-正常,1-临时冻结,2-永久冻结
     */
    private String accountStatus;
}
