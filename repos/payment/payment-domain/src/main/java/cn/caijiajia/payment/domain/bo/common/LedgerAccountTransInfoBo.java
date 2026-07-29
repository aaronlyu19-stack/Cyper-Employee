package cn.caijiajia.payment.domain.bo.common;

import cn.caijiajia.payment.common.req.MulShareInfo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 结算交易信息
 * 非 FullParam 结尾字段为上游系统传入原始信息
 * FullParam 结尾字段为 payment 填充参数
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class LedgerAccountTransInfoBo {

    /**
     * 代收交易订单号
     */
    private String userPayOrderNo;

    /**
     * 代收交易
     */
    private String userPayBizSerial;

    /**
     * 代收交易 trans_log.trans_serial
     */
    private String userPayTransSerialFullParam;

    /**
     * 当前分账流水号
     */
    private String ledgerMerchSerialFullParam;

    /**
     * 支付渠道实际分账信息
     */
    private List<MulShareInfo> mulShareInfoList;

}
