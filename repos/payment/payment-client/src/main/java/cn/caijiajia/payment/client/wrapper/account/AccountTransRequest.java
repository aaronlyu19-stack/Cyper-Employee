package cn.caijiajia.payment.client.wrapper.account;

import cn.caijiajia.payment.client.wrapper.paygw.BasePayGwRequest;
import lombok.Getter;
import lombok.Setter;

/**
 * 账户交易明细查询
 *
 * @author: wuqingwu
 * @create: 2025/08/22 14:42
 */
@Setter
@Getter
public class AccountTransRequest extends BasePayGwRequest {

    /**
     * 请求流水号 商户编号（8位）+交易发起系统交易日期时间（14位）+交易发起方系统流水号（10位）
     */
    private String outBizSerial;

    /**
     * 商户号
     */
    private String merchantId;

    /**
     * 渠道账户号
     */
    private String channelAccountNo;

    /**
     * 渠道会员号
     */
    private String channelMemberNo;

    /**
     * 页数
     */
    private String pageNum;
    /**
     * 每页条数
     */
    private String pageSize;
    /**
     * 开始时间 yyyyMMdd
     */
    private String startDate;
    /**
     * 结束时间 yyyyMMdd
     */
    private String endDate;
}
