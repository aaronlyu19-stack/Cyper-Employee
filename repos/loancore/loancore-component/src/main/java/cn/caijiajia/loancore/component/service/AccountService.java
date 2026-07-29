package cn.caijiajia.loancore.component.service;

import cn.caijiajia.loancore.common.req.AccountOpenReq;
import cn.caijiajia.loancore.common.resp.AccountOpenResp;
import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.component.bo.account.AccountBO;
import cn.caijiajia.loancore.component.mapper.AccountBoMapper;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.account.context.AccountOpenContext;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.function.enums.processor.AccountOpenProcessorType;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 信贷账户相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/3
 */
@Service
public class AccountService {

    @Autowired
    private ProcessorChain processorChain;
    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;

    /**
     * 开户
     * @param req 开户请求
     * @return 开户响应
     */
    @DistLock(lockKeyPreFix = "loancore:openAccount:", lockKey = {"#req.uid"})
    public AccountOpenResp openAccount(AccountOpenReq req) {
        final SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
        final AccountBO accountBO = AccountBoMapper.INSTANCE.convertAccountBO(req);
        AccountOpenContext context = new AccountOpenContext();
        context.setOrg(systemStatusDO.getOrg());
        context.setBusinessDate(systemStatusDO.getBusinessDate());
        context.setAccount(accountBO);

        // 执行调用处理器链
        processorChain.doProcess(context, AccountOpenProcessorType.getProcessorList());
        return context.getResult();
    }
}
