package cn.caijiajia.fundcore.bo.cert;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 凭证文件 匹配订单 BO
 *
 * @auth ：majc
 * @date ：2025/2/28
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertOrderParamsBo {

    /**
     * 资方借据号
     */
    private String loanReceiptNo;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 交易流水号
     */
    private String transSerial;

    /**
     * 资方账户号
     */
    private String fundAccountNo;

    /**
     * 期次
     */
    private String stageNo;

    /**
     * 文件日期
     */
    private String bizDate;
    /**
     * 凭证申请日期
     */
    private String applyDate;
    /**
     * 凭证类型
     */
    private String certType;



}
