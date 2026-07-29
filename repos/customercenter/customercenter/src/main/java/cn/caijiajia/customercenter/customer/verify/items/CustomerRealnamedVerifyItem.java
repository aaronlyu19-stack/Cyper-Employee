package cn.caijiajia.customercenter.customer.verify.items;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.enums.CustomerStatusEnum;
import cn.caijiajia.customercenter.base.req.customer.CustomerCreateReq;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * 用户是否已经实名校验
 * 1. 当前用户是否已经实名
 * 2. 如果实名，渠道给的姓名和身份证号是否与实名信息一致
 *
 * @author 付晓飞
 * @date 2024/5/20 3:06 下午
 */
@Component
public class CustomerRealnamedVerifyItem {

    /**
     * 用户是否已经实名校验
     *
     * @param data 客户创建请求
     * @param customer 客户信息
     * @throws CjjClientException 校验未通过时，抛出 CjjClientException
     */
    public void verify(CustomerCreateReq data, CustomerMainInfo customer) {
        if (customer != null && StringUtils.equals(customer.getStatus(), CustomerStatusEnum.CLOSED.name())) {
            ExceptionUtil.throwVerifyException(CodeEnum.CUSTOMER_STATUS_CLOSE_ERROR, data);
        }
        if (customer != null && !customer.certificateNoCanChange() && !StringUtils.equals(data.getCertificateNo(), customer.getCertificateNo())) {
            ExceptionUtil.throwVerifyException(CodeEnum.CCVE_CUSTOMER_REALNAMED_OTHER_CERTIFICATE_NO, data);
        }
    }
}
