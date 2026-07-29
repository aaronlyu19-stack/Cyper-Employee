package cn.caijiajia.fundcore.bo.customerinfo.aibank;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 百信银行客户信息变更 BO
 *
 * @author liuchenglong
 * @date 2021/07/09/3:06 下午
 */
@Data(staticConstructor = "build")
@Accessors(chain = true)
public class AiBankCustomerInfoUpdateBo {

    /**
     * 外部授信订单号
     * 即授信时传输的外部订单号
     */
    private String outerCreditOrderId;

    /**
     * 身份认证信息
     */
    private AiBankIdentityAuth identityAuth;

    /**
     * 用户基本信息
     */
    private AiBankClientBasicInfo clientBasicInfo;
}
