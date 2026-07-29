package cn.caijiajia.paymentengine.domain.bo.pay;

import cn.caijiajia.paymentengine.common.enums.PayTypeEnum;
import cn.caijiajia.paymentengine.common.request.BalancePayReq;
import cn.caijiajia.paymentengine.common.request.PointCorePayReq;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2018/12/16
 * Time:下午7:56
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TryPayBo {

    private PayTypeEnum payType;

    private String bizSerial;

    private String uid;

    private Integer amount;

    private String payAccount;

    private PointCorePayReq pointCorePayReq;

    private BalancePayReq balancePayReq;

    private String payId;

    private Boolean insertFlag;
}
