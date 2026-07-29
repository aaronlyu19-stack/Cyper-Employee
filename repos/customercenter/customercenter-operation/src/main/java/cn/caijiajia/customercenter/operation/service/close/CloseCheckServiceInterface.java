package cn.caijiajia.customercenter.operation.service.close;

import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;

/**
 * 功能描述：内部校验领域校验结果
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
public interface CloseCheckServiceInterface {

    /**
     * 检查用户是否可以注销
     * @param uid 用户ID
     * @return 系统校验结果，包含是否允许注销和部分详情
     */
    SystemCheckResult checkClose(String uid);
    
    /**
     * 获取系统类型
     * @return 系统枚举
     */
    InternalCheckSystemEnum getSystemType();
}