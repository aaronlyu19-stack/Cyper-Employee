package cn.sunline.cls.own.batch.syncloanlog;

import cn.caijiajia.loancore.common.dto.LoanLogDTO;
import cn.caijiajia.loancore.common.dto.LoanSyncDTO;
import cn.caijiajia.loancore.common.resp.IFundGwBaseResponse;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.sunline.cls.base.facility.datafix.constants.SyncStatus;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.LogInquirer;
import cn.sunline.cls.base.facility.converter.LoanLogSyncConverter;
import cn.sunline.cls.base.service.delegator.FundGwDelegator;
import cn.sunline.cls.infrastructure.server.repos.RLoanLogSyncTask;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.yer.dictionary.api.pp.protocol.LoanExtBo;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.caijiajia.feecalculator.common.bo.config.LendConfigs;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 账务流水同步服务实现类
 *
 * @author wangzhicheng
 **/
@Service
public class LoanLogSyncServiceImpl implements LoanLogSyncService{

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;

    @Autowired
    private LoanInquirer loanInquirer;

    @Autowired
    private LogInquirer logInquirer;

    @Autowired
    private RLoanLogSyncTask rLoanLogSyncTask;

    @Autowired
    private FundGwDelegator fundGwDelegator;

    private static final String INTERFACE_ID = "focusloanxd.loan.sync";
    private static final String CHANNEL = "SHHB";

    @Override
    public List<LoanLogSyncTask> findSyncTask(List<String> status, Integer limit, Integer shardingTotal, Integer shardingItem) {
        QLoanLogSyncTask qLoanLogSyncTask = QLoanLogSyncTask.loanLogSyncTask;
        return new JPAQueryFactory(clsEm)
                .select(qLoanLogSyncTask)
                .from(qLoanLogSyncTask)
                .where(
                        qLoanLogSyncTask.syncStatus.in(status)
                                .and(qLoanLogSyncTask.id.mod(shardingTotal.longValue()).eq(shardingItem.longValue()))
                ).limit(limit).fetch();
    }

    @Override
    public void handleSyncTasks(LoanLogSyncTask task) {
        // 查询账务流水数据
        String logUnionId = task.getLogUnionId();
        ClsLoan loan = loanInquirer.findLoanByBillNo(task.getBillNo());
        ClsLoanExt clsLoanExt = loanInquirer.findClsLoanExtByBillNo(task.getBillNo());
        ClsLoanLog loanLog = logInquirer.findLoanLogByLogUnionId(logUnionId);
        List<ClsTermLog> termLogs = logInquirer.findTermLogsByLogUnionId(logUnionId);
        List<ClsTermExtLog> termExtLogs = logInquirer.findTermExtLogsByLogUnionId(logUnionId);

        // 构建同步请求并推送
        LoanSyncDTO request = buildSyncRequest(
                loan,
                loanLog,
                clsLoanExt,
                termLogs,
                termExtLogs
        );
        IFundGwBaseResponse response = fundGwDelegator.sendRequest(INTERFACE_ID, JSON.toJSONString(request), IFundGwBaseResponse.class);

        // 根据响应结果更新任务状态
        SyncStatus status = determineSyncStatus(response);
        updateTaskStatus(task, status);
    }

    /**
     * 构建账务流水同步请求
     *
     * @param loan 借据
     * @param loanLog 借据日志
     * @param termLogs 分期日志列表
     * @param termExtLogs 分期扩展日志列表
     * @return 账务流水同步DTO
     */
    private LoanSyncDTO buildSyncRequest(ClsLoan loan,
                                         ClsLoanLog loanLog,
                                         ClsLoanExt clsLoanExt,
                                         List<ClsTermLog> termLogs,
                                         List<ClsTermExtLog> termExtLogs) {
        LoanSyncDTO request = new LoanSyncDTO();
        request.setChannel(CHANNEL);
        request.setRequestSerial(UUID.randomUUID().toString());

        // 填充是否为放款入账标识
        Optional.ofNullable(loanLog)
                .filter(log -> AdjustType.CREATION.equals(loanLog.getAdjustType()))
                .ifPresent(action -> request.setLendIncome(Indicator.Y.name()));

        // 填充借据日志信息
        Optional.ofNullable(loanLog)
                .ifPresent(log -> {
                    LoanLogDTO loanLogDTO = LoanLogSyncConverter.INSTANCE.toLoanLogDTO(log);
                    loanLogDTO.setRiskIntRate(loan.getRiskIntRate());
                    loanLogDTO.setPenRate(loan.getPenRate());

                    request.setChannelLoanEventId(log.getEventId());
                    request.setChannelUid(log.getUid());
                    request.setChannelOrderNo(log.getBillNo());
                    request.setLoanLog(loanLogDTO);
        });

        Optional.ofNullable(clsLoanExt)
                .ifPresent(ext -> {
                    LoanLogDTO loanLogDTO = request.getLoanLog();
                    if (loanLogDTO != null && ext.getExtension() != null) {
                        // 从extension中解析LoanExtBo
                        LoanExtBo loanExtBo = JSONObject.parseObject(ext.getExtension(), LoanExtBo.class);
                        if (loanExtBo != null) {
                            LendConfigs lendConfigs = loanExtBo.getLendConfigs();
                            if (lendConfigs != null) {
                                // 从lendConfigs中获取实际年化利率
                                loanLogDTO.setRealAnnualFeeRate(lendConfigs.getRealAnnualFeeRate());
                                // 从lendConfigs中获取实际年化利率（无返现）
                                loanLogDTO.setRealRateWithoutRebateAmount(lendConfigs.getRealRateWithRebateAmount());
                            }
                        }
                    }
                });

        // 填充分期日志信息
        Optional.ofNullable(termLogs)
                .filter(list -> !list.isEmpty())
                .ifPresent(list -> request.setTermLogs(LoanLogSyncConverter.INSTANCE.toTermLogDTOList(list)));

        // 填充分期扩展日志信息
        Optional.ofNullable(termExtLogs)
                .filter(list -> !list.isEmpty())
                .ifPresent(list -> request.setTermExtLogs(LoanLogSyncConverter.INSTANCE.toTermExtLogDTOList(list)));

        return request;
    }

    /**
     * 根据响应结果判断同步状态
     *
     * @param response 资金网关响应
     * @return 同步状态
     */
    private SyncStatus determineSyncStatus(IFundGwBaseResponse response) {
        return isResponseSuccess(response) ? SyncStatus.SUCCESS : SyncStatus.FAILED;
    }

    /**
     * 判断响应是否成功
     *
     * @param response 资金网关响应
     * @return true-成功，false-失败
     */
    private boolean isResponseSuccess(IFundGwBaseResponse response) {
        return response != null
                && "200".equals(response.getCode())
                && "SUCCESS".equals(response.getStatus());
    }

    /**
     * 更新任务状态
     *
     * @param task 同步任务
     * @param status 同步状态
     */
    private void updateTaskStatus(LoanLogSyncTask task, SyncStatus status) {
        task.setSyncStatus(status.name());
        rLoanLogSyncTask.save(task);
    }
}
