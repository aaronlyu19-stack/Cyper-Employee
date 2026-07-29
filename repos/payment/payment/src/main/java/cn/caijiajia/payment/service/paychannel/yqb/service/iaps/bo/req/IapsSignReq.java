package cn.caijiajia.payment.service.paychannel.yqb.service.iaps.bo.req;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 平安付互联网收单系统
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class IapsSignReq extends IapsReq {
    /**
     * 业务类型
     */
    private String bizType;
    /**
     * 银行编码
     */
    private String bankShort;
    /**
     * 用户证件类型
     */
    private String customerIdType;
    /**
     * 业务场景
     */
    private String businessScene;
}
