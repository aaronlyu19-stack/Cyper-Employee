package cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.resp;

import cn.caijiajia.payment.service.paychannel.kuaiqianpay.constants.TradeStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-05-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractUserPayResultResp {

    private TradeStatus status;

    private String respCode;

    private String respMsg;

    /**
     * ‘S’－交易成功<p>
     * ‘F’－交易失败<p>
     * ‘P’－交易挂起<p>
     * <p>
     * <p>
     * 如交易类型为退货则值为：<p>
     * ‘F’－交易失败<p>
     * ’S’—退货申请成功<p>
     * ‘D’—已提交收单行<p>
     * 不为空
     */
    private String txnStatus;
    /**
     * 1 表示本交易已经被撤销<p>
     * 0 表示本交易正常未被撤销<p>
     * 不为空
     */
    private String voidFlag;

    /**
     * null：未请求进行非足额代扣
     * 0：未触发非足额代扣的业务流程
     * 1：触发了非足额代扣业务流程，且进行过余额查询
     * 2：触发了非足额代扣业务流程，但未进行过余额查询
     */
    private String nonFullPayoutFlag;

    /**
     * 实际扣款金额，仅当非足额代扣时返回
     */
    private Long payAmount;
}
