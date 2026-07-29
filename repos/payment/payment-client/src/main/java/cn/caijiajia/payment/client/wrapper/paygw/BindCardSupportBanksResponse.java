package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.common.bo.BindCardBankInfo;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.Data;

import java.util.List;

/**
 * 绑卡支持银行列表响应
 * @version 1.0.0
 * @date 2021/11/4
 */
@Data
public class BindCardSupportBanksResponse implements IBaseResult {
    /**
     * code
     */
    private String code;

    /**
     * 提示信息
     */
    private String message;

    /**
     * 支持绑卡的银行信息
     */
    private List<BindCardBankInfo> bindCardBankInfoList;
}
