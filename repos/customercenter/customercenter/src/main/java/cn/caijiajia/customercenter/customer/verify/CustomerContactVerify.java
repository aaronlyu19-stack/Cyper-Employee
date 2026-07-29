package cn.caijiajia.customercenter.customer.verify;

import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.customercenter.base.enums.CustomerStatusEnum;
import cn.caijiajia.customercenter.base.req.CustomerMobileReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactCreateReq;
import cn.caijiajia.customercenter.base.util.AnnotationValidateUtils;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 客户联系信息校验服务
 *
 * @author 付晓飞
 * @date 2024/6/6 2:19 下午
 */
@Component
public class CustomerContactVerify {

    @Resource
    private CommonConfigs commonConfigs;

    /**
     * 添加客户联系方式校验
     * 校验内容：检查客户是否存在；客户状态是否为注销；客户联系人信息数据是否为空；
     *
     * @param customerMobileReq 客户状态信息
     * @throws CjjClientException 校验异常时抛出
     */
    public void customerMobileAddVerify(CustomerMobileReq customerMobileReq, CustomerMainInfo mainInfo) {
        if (mainInfo == null) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_NOT_EXIST, "customerMobileAddVerify", customerMobileReq.getUid());
        }
        if (StringUtils.equals(mainInfo.getStatus(), CustomerStatusEnum.CLOSED.name())) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_STATUS_CLOSE_ERROR, "customerMobileAddVerify", customerMobileReq.getUid());
        }
    }

    /**
     * 客户联系人创建校验
     * 校验内容：检查客户是否存在；客户状态是否为注销；客户联系人信息数据是否为空；手机号和关系是否正常
     *
     * @param contactCreateReq 客户状态信息
     * @throws CjjClientException 校验异常时抛出
     */
    public void customerContactCreateVerify(CustomerContactCreateReq contactCreateReq, CustomerMainInfo mainInfo) {
        if (mainInfo == null) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_NOT_EXIST, "customerContactCreate", contactCreateReq.getUid());
        }
        if (StringUtils.equals(mainInfo.getStatus(), CustomerStatusEnum.CLOSED.name())) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_STATUS_CLOSE_ERROR, "customerContactCreate", contactCreateReq.getUid());
        }
        if (commonConfigs.getIsCqxdOrZhx() != 1) {
            contactCreateReq.getContactList().forEach(x -> {
                // 暂不校验联系人手机号是否和本人手机号重复
                if (x.getContactRelation() == ContactRelationEnum.USER_RELATION_SELF) {
                    ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CQPME_CONTACT_RELATION_ERR, "customerContactCreate", contactCreateReq.getUid());
                }
                if (StringUtils.equals(x.getContactMobile(), mainInfo.getLatestMobile())) {
                    ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CQPME_CONTACT_MOBILE_ERR, "customerContactCreate", contactCreateReq.getUid());
                }
                AnnotationValidateUtils.validate(x);
            });
        }
    }
}
