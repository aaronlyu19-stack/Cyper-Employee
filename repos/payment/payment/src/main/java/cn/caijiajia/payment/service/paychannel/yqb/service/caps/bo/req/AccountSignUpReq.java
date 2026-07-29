package cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-01-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountSignUpReq {
    /**
     * 发起渠道
     */
    private String channel;
    /**
     * 来源系统名
     */
    private String system;
    /**
     * 数据来源
     */
    private String coOperCode;
    /**
     * 对应商户号
     */
    private String merchantNo;
    /**
     * 商户会员编号
     */
    private String partnerId;
    /**
     * 绑定手机号
     */
    private String bindMobile;
    /**
     * 真实姓名
     */
    private String realName;
    /**
     * 证件类型
     */
    private String identityType;
    /**
     * 证件号码
     */
    private String identityNumber;
}
