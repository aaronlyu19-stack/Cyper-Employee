package cn.caijiajia.customercenter.customer.verify;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.enums.CustomerStatusEnum;
import cn.caijiajia.customercenter.base.req.CustomerSupplementDto;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.springframework.stereotype.Component;

/**
 * 客户补件校验
 *
 * @author 付晓飞
 * @date 2024/6/28 上午10:29
 */
@Component
public class CustomerSupplementVerify {

    /**
     * 创建补件项校验
     * @param req       补件项创建请求
     * @throws CjjClientException 校验异常时抛出
     */
    public void createSupplementVerify(CustomerSupplementDto req, CustomerMainInfo mainInfo) {
        // 校验客户是否存在
        if (mainInfo == null) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_NOT_EXIST, "createSupplementVerify", req);
        }
        // 客户状态是否为注销
        if (org.apache.commons.lang3.StringUtils.equals(mainInfo.getStatus(), CustomerStatusEnum.CLOSED.name())) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_STATUS_CLOSE_ERROR, "createSupplementVerify", req.getUid());
        }
    }

}
