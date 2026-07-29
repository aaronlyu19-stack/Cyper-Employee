package cn.caijiajia.payment.service.paychannel.yqb.bo.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-01-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YqbRepayResultResp {
    /**
     * 商户还款流水号
     */
    private String bizSerial;
    /**
     * 还款状态
     */
    private Status status;
    /**
     * 响应编码
     */
    private String respCode;
    /**
     * 响应描述
     */
    private String respMsg;
    /**
     * 还款交易码
     */
    private String transCode;
    /**
     * 还款交易描述
     */
    private String transDesc;
    /**
     * 交易金额
     */
    private Integer transAmount;

    public void refreshStatus(String statusStr) {
        if ("S".equals(statusStr)) {
            status = Status.SUCCESS;
        } else if ("F".equals(statusStr)) {
            status = Status.FAILURE;
        } else if ("P".equals(statusStr)) {
            status = Status.PRECESSING;
        } else if ("C".equals(statusStr)) {
            status = Status.CLOSED;
        }
    }

    public enum Status {
        /**
         * 成功
         */
        SUCCESS,
        /**
         * 失败
         */
        FAILURE,
        /**
         * 处理中
         */
        PRECESSING,
        /**
         * 已关闭
         */
        CLOSED
    }
}
