package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 福琪-渤海资方还款状态信息
 *
 * @Author wangjingyuan
 * @Date 2019-09-02 18:13
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayResultReconInfo {

    /**
     * 还款流水号
     */
    private String bizSerial;

    /**
     * 对账类型
     */
    private String reconType;

    /**
     * 交易日期
     */
    private Date transDate;

    /**
     * 总金额
     */
    private BigDecimal repayAmount;

    /**
     * 还款状态
     */
    private TransResultStatus transStatus;

    /**
     * 原始字符串
     */
    private String originData;
}
