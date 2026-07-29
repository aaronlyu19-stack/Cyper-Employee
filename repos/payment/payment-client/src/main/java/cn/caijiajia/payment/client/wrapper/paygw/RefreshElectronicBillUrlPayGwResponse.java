package cn.caijiajia.payment.client.wrapper.paygw;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;

/**
 * RefreshElectronicBillUrlPayGwResponse
 *
 * @author Chongming Zhou
 */
@Getter
@Setter
@ToString
public class RefreshElectronicBillUrlPayGwResponse extends BaseTransResultResponse implements IBaseResult {
}
