package cn.caijiajia.customercenter.operation.service;

import cn.caijiajia.customercenter.operation.po.UserOperationLog;
import cn.caijiajia.customercenter.operation.repository.UserOperationLogRepository;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 功能描述：运营端用户操作日志表服务类
 *
 * @author 刘豪
 * @date 2024/7/1 15:52
 */
@Service
@Slf4j
public class UserOperationLogService {

    @Resource
    private UserOperationLogRepository userOperationLogRepository;

    /**
     * 创建用户操作日志。
     * <p>
     * 通过此方法记录用户的操作行为，包括操作类型、数据类型、操作结果等信息。
     * 通过ThreadLocal获取当前操作人的UID和姓名，以及操作IP，以便完整记录操作细节。
     *
     * @param uid           用户ID，用于标识操作用户。
     * @param customerNo    客户编号，标识操作对象。
     * @param operationType 操作类型，例如查询、修改、删除等。
     * @param dataType      操作涉及的数据类型，如用户信息、订单信息等。
     * @param result        操作结果，可以是具体的业务结果或操作状态。
     */
    public void createUserOperationLog(String uid, String customerNo, String operationType, String dataType,
                                       String result,String queryParam) {
        UserOperationLog userOperationLog = new UserOperationLog();
        // 从ThreadLocal中获取当前操作人的UID和姓名，设置到日志对象中
        userOperationLog.setOperationBy(ParameterThreadLocal.getUid());
        userOperationLog.setOperatorName(ParameterThreadLocal.getName());
        userOperationLog.setUid(uid);
        userOperationLog.setCustomerNo(customerNo);
        userOperationLog.setOperationType(operationType);
        userOperationLog.setDataType(dataType);
        userOperationLog.setOperatorIp(ParameterThreadLocal.getRemoteAddr());
        userOperationLog.setOperationResult(result);
        userOperationLog.setQueryParam(queryParam);
        // 保存用户操作日志
        userOperationLogRepository.save(userOperationLog);
    }
}
