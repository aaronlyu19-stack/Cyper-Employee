package cn.caijiajia.customercenter.operation.service.closecheck;

import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;

/**
 * 功能描述：注销校验服务接口
 *
 * @author 刘豪
 * @date 2024/5/27 17:36
 */
public interface CheckServiceInterface {


    /**
     * 注销校验
     *
     * @param uid 用户id
     * @return 注销校验报告
     */
   CustomerCloseAuditReport checkClose(String uid);
}
