package cn.caijiajia.payment.common.configuration.entity.merchpay;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019/9/2
 */
@Data
public class FuQiTempConfig {

    /**
     * 银行编码
     */
    private String bankCode;

    /**
     * 开户行所在省市编码
     */
    private String cityCode;

    /**
     * 开户支行名称
     */
    private String branchBankName;
}
