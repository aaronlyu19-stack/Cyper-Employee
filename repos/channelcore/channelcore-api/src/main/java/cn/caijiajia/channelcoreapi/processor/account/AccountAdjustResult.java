package cn.caijiajia.channelcoreapi.processor.account;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.credit.RiskAccountOperationEnum;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustStatus;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.processor.BaseProcess;
import cn.caijiajia.channelcoreapi.repository.po.RiskAccountOperationRecord;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 查询调额调价结果
 *
 * @author wangtaotao
 * @date 2024/12/25 10:57
 */
@Service
public class AccountAdjustResult extends BaseProcess<AccountAdjustContext> {

    @Autowired
    private RiskAccountOperationService riskAccountOperationService;

    /**
     * 1.查询调额调价结果
     * 2.更新调额调价记录
     *
     * @param processContext       业务流上下文
     * @param accountAdjustContext 撞库上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<AccountAdjustContext> processContext, AccountAdjustContext accountAdjustContext) {
        loadCheck(accountAdjustContext);
        final AccountAdjustBO accountAdjustBO = accountAdjustContext.getAccountAdjustBO();

        // 查询渠道调额调价结果
        riskAccountOperationService.accountAdjustQuery(accountAdjustBO);

        if (AccountAdjustStatus.PROCESSING.equals(accountAdjustBO.getAdjustStatus())) {
            final String channel = accountAdjustBO.getChannel();
            final String bizSerial = accountAdjustBO.getBizSerial();
            final RiskAccountOperationEnum operation = accountAdjustBO.getOperation();
            final String uid = accountAdjustBO.getUid();
            final RiskAccountOperationRecord accountOperationRecord = riskAccountOperationService.findByChannelAndRequestSerial(channel, bizSerial, operation, uid);
            // 进件最多重试3天
            if (accountOperationRecord != null && LocalDateTime.now().isBefore(DateUtil.plus(accountOperationRecord.getCreatedAt(), 3, ChronoUnit.DAYS))) {
                return createPausedProcessResult("查询渠道调额调价处理中");
            }
        }

        return createSuccessProcessResult();
    }

    @Override
    protected void handException(ProcessContext<AccountAdjustContext> processContext, AccountAdjustContext bizData, Exception exception) {

    }

    /**
     * 上下文加载检查
     * 异步任务提交或节点重启场景下重新执行processor前置检查
     *
     * @param accountAdjustContext 进件上下文业务对象
     */
    protected void loadCheck(AccountAdjustContext accountAdjustContext) {
        if (accountAdjustContext == null) {
            throw new IllegalArgumentException("accountAdjustContext cannot be null");
        }
        // 加载业务对象
        final AccountAdjustBO accountAdjustBO = accountAdjustContext.getAccountAdjustBO();
        if (accountAdjustBO == null) {
            final String channel = accountAdjustContext.getChannel();
            final String accountAdjustSerial = accountAdjustContext.getAccountAdjustSerial();
            final RiskAccountOperationEnum operation = accountAdjustContext.getOperation();
            final String uid = accountAdjustContext.getUid();
            final RiskAccountOperationRecord accountOperationRecord = riskAccountOperationService.findByChannelAndRequestSerial(channel, accountAdjustSerial, operation, uid);
            ValidateUtil.checkArgument(accountOperationRecord != null, "accountAdjustBO cannot be null");
            accountAdjustContext.setAccountAdjustBO(JSON.parseObject(accountOperationRecord.getOperationInfo(), AccountAdjustBO.class));
        }
    }

    @Override
    public String getName() {
        return "查询调额调价结果";
    }
}
