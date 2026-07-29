package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 放款对账内容
 *
 * @Author wangjingyuan
 * @Date 2019-06-23 15:15
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendReconInfo {

    /**
     * 对账类型
     */
    private String reconType;

    /**
     * 借款状态
     */
    private TransResultStatus transStatus;

    /**
     * 借据号
     */
    private String transId;

    /**
     * 借款金额
     */
    private BigDecimal transAmt;

    /**
     * 申请日期, yyyy-MM-dd
     */
    private String transDate;

    /**
     * 原始字符串，经过BASE64编码
     */
    private String originData;

}
