package cn.caijiajia.customercenter.customer.verify.items;

import cn.caijiajia.customercenter.base.enums.CertificateType;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.enums.CustomerRealnameStatus;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.date.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * 校验证件号码是否已经存在
 *      判断证件号是否已经存在未注销的客户数据
 *
 * @author 付晓飞
 * @date 2024/5/11 4:28 下午
 */
@Component
public class CertificateNoExistVerifyItem {

    @Autowired
    private ICustomerMainService customerMainService;
    @Autowired
    private CustomerConfigs customerConfigs;

    /**
     * 校验证件号码是否已经存在
     * @param certificateType       证件类型
     * @param certificateNo         证件号码
     * @param uid                   用户ID
     * @throws CjjClientException   校验未通过时抛出异常
     */
    public void verify(CertificateType certificateType,
                       String certificateNo,
                       String uid) {
        final CustomerMainInfo customer = customerMainService.findCustomer(certificateType, certificateNo);
        if (customer != null && !customer.getUid().equals(uid)) {
            // 用户实名时拦截
            ExceptionUtil.throwVerifyException(CodeEnum.CCVE_CERTIFICATE_NO_EXIST, certificateType, certificateNo);
        }
        List<CustomerMainInfo> allCustomer = customerMainService.findCustomerByCertificateNo(certificateType, certificateNo);

        // allCustomer 取配置（默认1个小时内）多久时间内存在的客户实名状态是0的返回可重试错误
        allCustomer.stream()
                .filter(customerMainInfo -> customerMainInfo.getCreatedAt().after(DateUtil.offsetMinute(new Date(), -1* Math.abs(customerConfigs.getCustomerCreateBeforeTimeVerify()))))
                .filter(customerMainInfo -> customerMainInfo.getRealname().equals(CustomerRealnameStatus.TO_REALNAME.getCode()))
                .findFirst()
                .ifPresent(customerMainInfo -> ExceptionUtil.throwVerifyException(CodeEnum.CCVE_CUSTOMER_REALNAMED_OCCUPY_ERROR, certificateType, certificateNo));
    }

}
