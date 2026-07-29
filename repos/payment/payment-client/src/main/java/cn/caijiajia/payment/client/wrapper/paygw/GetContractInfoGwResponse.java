package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.Getter;
import lombok.Setter;

/**
 * 代付申请
 *
 * @date 2021-10-31 15:14
 */
@Setter
@Getter
public class GetContractInfoGwResponse extends BaseTransResultResponse implements IBaseResult {

    /**
     * 静态协议展示 url
     */
    private String contractUrl;

    /**
     * 协议标题
     */
    private String contractTitle;

}
