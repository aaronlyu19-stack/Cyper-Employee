package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 银联卡bin查询结果响应
 *
 * @date 2021-09-24
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardBinGateWayResp implements IBaseResult {

    /**
     * 卡bin
     */
    private String cardBin;

    /**
     * 卡类型
     */
    private String cardType;

    /**
     * 卡号长度
     */
    private Integer cardNoLength;

    /**
     * 发卡行编号
     */
    private String bankCode;

    /**
     * 发卡行名称
     */
    private String bankName;

    /**
     * 发卡行简称
     */
    private String bankShortName;

    /**
     * 银行缩写编码
     */
    private String bankAbbr;

    /**
     * 应答状态，00000000：成功；其他为失败
     */
    private String respCode;

    /**
     * 应答信息，返回详细的操作结果信息
     */
    private String respMsg;

}
