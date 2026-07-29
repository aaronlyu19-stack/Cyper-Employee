package cn.caijiajia.accountingoperation.service.accountadjust;

import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustLogResp;
import cn.caijiajia.accountingoperation.common.req.accountadjust.AccountAdjustConfigLogReq;
import cn.caijiajia.accountingoperation.domain.AdjustConfigOperationLog;

/**
 * 调账规则配置操作日志相关处理接口
 * create by fuxiaofei
 * at 2021/9/10 10:49 上午
 */
public interface AdjustConfigOperationService {

    /**
     * 调账规则配置操作日志单条插入
     * @param logDO     操作日志实体类
     * @return      成功插入条数
     */
    int save(AdjustConfigOperationLog logDO);

    /**
     * 根据条件查询日志记录
     * @param logReq        查询条件
     * @return  日志记录
     */
    RepayReverseAdjustLogResp query(AccountAdjustConfigLogReq logReq);

}
