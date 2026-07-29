package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.payment.common.enums.AccountOperationType;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountLogListReq;
import cn.caijiajia.payment.common.resp.paymgr.account.AccountLogVo;
import cn.caijiajia.payment.domain.dto.account.AccountLogDo;
import cn.caijiajia.payment.repository.dto.TAccountLog;
import cn.caijiajia.payment.repository.dto.TAccountLogExample;
import cn.caijiajia.payment.repository.dto.converter.AccountMapping;
import cn.caijiajia.payment.repository.manager.master.IAccountLogRepository;
import cn.caijiajia.payment.repository.master.TAccountLogMapper;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 账户日志操作
 *
 * @author: wuqingwu
 * @create: 2025/08/21 16:22
 */
@Repository
public class AccountLogRepositoryImpl implements IAccountLogRepository {

    @Autowired
    private TAccountLogMapper accountLogMapper;

    /**
     * 新增
     * @param accountLogDo 账户日志
     * @return 新增结果
     */
    @Override
    public int insertSelective(AccountLogDo accountLogDo) {
        TAccountLog tAccountLog = AccountMapping.INSTANCE.convertTAccountLog(accountLogDo);
        return accountLogMapper.insertSelective(tAccountLog);
    }

    /**
     * 根据BPM工单号更新
     * @param accountLogDo 账户日志
     * @return 更新结果
     */
    @Override
    public int updateByWorkOrderNo(AccountLogDo accountLogDo) {
        TAccountLogExample example = new TAccountLogExample();
        example.createCriteria().andWorkOrderNoEqualTo(accountLogDo.getWorkOrderNo());
        TAccountLog tAccountLog = AccountMapping.INSTANCE.convertTAccountLog(accountLogDo);
        tAccountLog.setWorkOrderNo(null);
        return accountLogMapper.updateByExampleSelective(tAccountLog,example);
    }

    /**
     * 根据BPM工单号查询
     * @param workOrderNo 工单号
     * @return 账户日志
     */
    @Override
    public AccountLogDo getByWorkOrderNo(String workOrderNo) {
        TAccountLogExample example = new TAccountLogExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        List<TAccountLog> tAccountLogs = accountLogMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(tAccountLogs)){
            return null;
        }
        return AccountMapping.INSTANCE.convertAccountLogDo(tAccountLogs.get(0));
    }

    /**
     * 根据账户id、操作类型、状态查询
     * @param accountId 账户id
     * @param accountOperationTypes 操作类型
     * @param status 状态
     * @return 账户日志
     */
    @Override
    public List<AccountLogDo> selectByAccIdAndTypesAndStatus(String accountId, List<AccountOperationType> accountOperationTypes, AccountStatus status) {

        TAccountLogExample example = new TAccountLogExample();
        TAccountLogExample.Criteria criteria = example.createCriteria().andAccountIdEqualTo(accountId);
        if (CollectionUtils.isNotEmpty(accountOperationTypes)){
            criteria.andOperationTypeIn(accountOperationTypes.stream().map(AccountOperationType::name).distinct().collect(Collectors.toList()));
        }
        if(status != null){
            criteria.andStatusEqualTo(status.name());
        }

        List<TAccountLog> tAccountLogs = accountLogMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(tAccountLogs)){
            return Collections.emptyList();
        }
        return tAccountLogs.stream().map(AccountMapping.INSTANCE::convertAccountLogDo).collect(Collectors.toList());
    }

    /**
     * 分页查询账户日志
     * @param req 请求
     * @return 账户日志
     */
    @Override
    public PagingResult<AccountLogVo> queryPageList(QueryAccountLogListReq req) {
        TAccountLogExample example = new TAccountLogExample();
        example.setOrderByClause("created_at DESC");
        example.createCriteria().andAccountIdEqualTo(req.getAccountId());

        PageInfo<TAccountLog> tAccountLogPage = PageHelper.startPage(req.getPageNum(), req.getPageSize())
                .doSelectPageInfo(() -> accountLogMapper.selectByExample(example));

        return AccountMapping.INSTANCE.convertAccountLogVoPage(tAccountLogPage);
    }

}
