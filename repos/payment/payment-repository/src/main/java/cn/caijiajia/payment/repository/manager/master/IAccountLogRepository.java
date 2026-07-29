package cn.caijiajia.payment.repository.manager.master;

import cn.caijiajia.payment.common.enums.AccountOperationType;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountLogListReq;
import cn.caijiajia.payment.common.resp.paymgr.account.AccountLogVo;
import cn.caijiajia.payment.domain.dto.account.AccountLogDo;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;

import java.util.List;

/**
 * 账户日志操作
 *
 * @author: wuqingwu
 * @create: 2025/08/21 16:22
 */
public interface IAccountLogRepository {
    /**
     * 新增
     * @param accountLogDo 账户日志
     * @return 新增结果
     */
    int insertSelective(AccountLogDo accountLogDo);

    /**
     * 根据BPM工单号更新
     * @param accountLogDo 账户日志
     * @return 更新结果
     */
    int updateByWorkOrderNo(AccountLogDo accountLogDo);

    /**
     * 根据BPM工单号查询
     * @param workOrderNo 工单号
     * @return 账户日志
     */
    AccountLogDo getByWorkOrderNo(String workOrderNo);

    /**
     * 根据账户id和类型查询
     * @param accountId 账户id
     * @param accountOperationTypes 类型
     * @param status 状态
     * @return 账户日志
     */
    List<AccountLogDo> selectByAccIdAndTypesAndStatus(String accountId, List<AccountOperationType> accountOperationTypes, AccountStatus status);

    /**
     * 分页查询账户日志
     * @param req 请求
     * @return 账户日志
     */
    PagingResult<AccountLogVo> queryPageList(QueryAccountLogListReq req);
}
