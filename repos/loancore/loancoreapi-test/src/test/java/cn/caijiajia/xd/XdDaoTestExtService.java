package cn.caijiajia.xd;

import cn.caijiajia.DataFileUtil;
import cn.caijiajia.LoanCheckData;
import cn.caijiajia.loancore.common.type.LoanAction;
import cn.caijiajia.loancore.common.type.LoanRegStatus;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.*;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
public class XdDaoTestExtService {
    @Autowired
    private LoanRepository loanRepository;
    @Autowired
    private TermRepository termRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private LoanLogRepository loanLogRepository;
    @Autowired
    private TermLogRepository termLogRepository;
    @Autowired
    private LedgerSeqRepository ledgerSeqRepository;
    @Autowired
    private LoanCodeRepository loanCodeRepository;
    @Autowired
    private LoanRegRepository loanRegRepository;
    @Autowired
    private LoanDefRepository loanDefRepository;
    @Autowired
    private LoanExtRepository loanExtRepository;
    @Autowired
    private TermExtRepository termExtRepository;
    @Autowired
    private TermExtLogRepository termExtLogRepository;
    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    @Qualifier("lcJdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    /**
     * 清理批处理任务的执行状态
     * 用于测试场景中清理失败或运行中的批处理任务，避免JobExecutionAlreadyRunningException和NullPointerException
     * 如果批处理表不存在，则跳过此操作
     *
     * 清理顺序：
     * 1. BATCH_STEP_EXECUTION_CONTEXT
     * 2. BATCH_STEP_EXECUTION
     * 3. BATCH_JOB_EXECUTION_CONTEXT
     * 4. BATCH_JOB_EXECUTION_PARAMS
     * 5. BATCH_JOB_EXECUTION
     * 6. BATCH_JOB_INSTANCE (关键：避免孤立记录导致NPE)
     */
    @Transactional(rollbackFor = Exception.class)
    public void cleanBatchJobExecutions(String billNo) {
        try {
            // 步骤1: 查找与billNo相关的job_execution_id（billNo作为字符串参数）
            String findExecutionsSql = "SELECT DISTINCT job_execution_id FROM BATCH_JOB_EXECUTION_PARAMS WHERE string_val = ?";
            List<Long> executionIds = jdbcTemplate.queryForList(findExecutionsSql, Long.class, billNo);

            // 步骤2: 收集对应的job_instance_id
            List<Long> instanceIds = Lists.newArrayList();
            if (!executionIds.isEmpty()) {
                String findInstancesSql = "SELECT DISTINCT job_instance_id FROM BATCH_JOB_EXECUTION WHERE job_execution_id IN (" +
                        executionIds.stream().map(String::valueOf).collect(Collectors.joining(",")) + ")";
                instanceIds = jdbcTemplate.queryForList(findInstancesSql, Long.class);
                log.info("Found {} job executions and {} job instances for billNo: {}",
                        executionIds.size(), instanceIds.size(), billNo);
            }

            // 步骤3: 如果没找到，尝试通过job_name查找所有TestDailyCuttingJob相关的instance
            if (executionIds.isEmpty()) {
                log.info("No batch job executions found for billNo: {}, trying to clean by job_name", billNo);
                String findInstancesByJobNameSql = "SELECT job_instance_id FROM BATCH_JOB_INSTANCE WHERE job_name = 'TestDailyCuttingJob'";
                instanceIds = jdbcTemplate.queryForList(findInstancesByJobNameSql, Long.class);

                if (!instanceIds.isEmpty()) {
                    // 查找这些instance对应的execution
                    String findExecutionsByInstanceSql = "SELECT job_execution_id FROM BATCH_JOB_EXECUTION WHERE job_instance_id IN (" +
                            instanceIds.stream().map(String::valueOf).collect(Collectors.joining(",")) + ")";
                    executionIds = jdbcTemplate.queryForList(findExecutionsByInstanceSql, Long.class);
                    log.info("Found {} job instances and {} executions by job_name", instanceIds.size(), executionIds.size());
                }
            }

            if (executionIds.isEmpty() && instanceIds.isEmpty()) {
                log.info("No batch job executions to clean");
                return;
            }

            // 步骤4: 删除execution相关记录（按依赖顺序）
            for (Long executionId : executionIds) {
                // 删除step execution context
                jdbcTemplate.update("DELETE FROM BATCH_STEP_EXECUTION_CONTEXT WHERE step_execution_id IN " +
                        "(SELECT step_execution_id FROM BATCH_STEP_EXECUTION WHERE job_execution_id = ?)", executionId);

                // 删除step execution
                jdbcTemplate.update("DELETE FROM BATCH_STEP_EXECUTION WHERE job_execution_id = ?", executionId);

                // 删除job execution context
                jdbcTemplate.update("DELETE FROM BATCH_JOB_EXECUTION_CONTEXT WHERE job_execution_id = ?", executionId);

                // 删除job execution params
                jdbcTemplate.update("DELETE FROM BATCH_JOB_EXECUTION_PARAMS WHERE job_execution_id = ?", executionId);

                // 删除job execution
                jdbcTemplate.update("DELETE FROM BATCH_JOB_EXECUTION WHERE job_execution_id = ?", executionId);
            }

            // 步骤5: 【关键】删除job_instance记录，避免孤立记录导致NullPointerException
            for (Long instanceId : instanceIds) {
                int deleted = jdbcTemplate.update("DELETE FROM BATCH_JOB_INSTANCE WHERE job_instance_id = ?", instanceId);
                if (deleted > 0) {
                    log.debug("Deleted job_instance_id: {}", instanceId);
                }
            }

            log.info("Cleaned {} batch job executions and {} job instances for billNo: {}",
                    executionIds.size(), instanceIds.size(), billNo);
        } catch (Exception e) {
            // 如果批处理表不存在或清理失败，记录警告但不中断测试
            log.warn("Failed to clean batch job executions for billNo: {}, error: {}", billNo, e.getMessage());
        }
    }

    /**
     * 修复批处理任务的引用关系
     * 用于测试场景中确保批处理任务的job_execution_id和job_instance_id正确关联
     * 如果批处理表不存在，则跳过此操作
     */
    @Transactional(rollbackFor = Exception.class)
    public void fixBatchJobReferences(String billNo) {
        try {
            // 更新batch_job_execution_params表，将string_val设置为job_execution_id
            String updateParamsSql = "UPDATE BATCH_JOB_EXECUTION_PARAMS SET string_val = job_execution_id WHERE string_val = ?";
            jdbcTemplate.update(updateParamsSql, billNo);

            // 更新batch_job_instance表，将job_key设置为job_instance_id
            String updateInstanceSql = "UPDATE BATCH_JOB_INSTANCE SET job_key = job_instance_id " +
                    "WHERE job_instance_id IN (" +
                    "  SELECT job_instance_id FROM BATCH_JOB_EXECUTION " +
                    "  WHERE job_execution_id IN (" +
                    "    SELECT job_execution_id FROM BATCH_JOB_EXECUTION_PARAMS WHERE string_val = ?" +
                    "  )" +
                    ")";
            jdbcTemplate.update(updateInstanceSql, billNo);
        } catch (Exception e) {
            // 如果批处理表不存在或更新失败，记录警告但不中断测试
            log.warn("Failed to fix batch job references for billNo: {}, error: {}", billNo, e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void clearLoanData(String uid) {
        loanRepository.deleteByUid(uid);
        termRepository.deleteByUid(uid);
        orderRepository.deleteByUid(uid);
        loanLogRepository.deleteByUid(uid);
        termLogRepository.deleteByUid(uid);
        termExtLogRepository.deleteByUid(uid);
        ledgerSeqRepository.deleteByUid(uid);
        loanCodeRepository.deleteByUid(uid);
        loanRegRepository.deleteByUid(uid);
        loanDefRepository.deleteByUid(uid);
        loanExtRepository.deleteByUid(uid);
        termExtRepository.deleteByUid(uid);
    }

    public LoanCheckData findLoanCheckData(String uid) {
        LoanCheckData checkData = new LoanCheckData();
        ILoanDao dao = daoFactory.getDao(ILoanDao.class);
        List<LoanDO> loanList = dao.findLoanList(uid);
        checkData.loanMap = loanList.stream().collect(Collectors.toMap(LoanDO::getBillNo, e -> e));

        ILoanLogDao logDao = daoFactory.getDao(ILoanLogDao.class);
        List<LoanLogDO> loanDOS = logDao.findLoanLogList(uid);
        checkData.loanLogDOMap = loanDOS.stream().collect(Collectors.groupingBy(LoanLogDO::getAdjustId,Collectors.toMap(LoanLogDO::getBillNo, e -> e)));

        ITermDao termDao = daoFactory.getDao(ITermDao.class);
        List<TermDO> termList = termDao.findTermList(uid);
        checkData.termMap = termList.stream().collect(Collectors.toMap(it->LoanCheckData.termMapKey(it.getBillNo(), it.getTermNo()), e -> e));

        ITermLogDao ITermLogDao = daoFactory.getDao(ITermLogDao.class);
        List<TermLogDO> termLogList = ITermLogDao.findTermLogList(uid);

        termLogList.stream().forEach(it -> {
            checkData.termLogDOMap.putIfAbsent(it.getAdjustId(), Maps.newHashMap());
            Map<String, TermLogDO> stringClsTermLogEntityMap = checkData.termLogDOMap.get(it.getAdjustId());
            stringClsTermLogEntityMap.put(LoanCheckData.termMapKey(it.getBillNo(), it.getTermNo()), it);
        });

        ILoanCodeDao iLoanCodeDao = daoFactory.getDao(ILoanCodeDao.class);
        List<LoanCodeDO> loanCodeDOList = iLoanCodeDao.findByUid(uid);
        loanCodeDOList.stream().forEach(it -> {
            checkData.loanCodeMap.putIfAbsent(LoanCheckData.termMapKey(it.getBillNo(), it.getTermNo()), Lists.newArrayList());
            checkData.loanCodeMap.get(LoanCheckData.termMapKey(it.getBillNo(), it.getTermNo())).add(it);
        });

        return checkData;
    }

    public void initLoan(String loanPath, String termPath) {

        List<LoanRegDO> loanRegDOS = DataFileUtil.readFileList(loanPath, LoanRegDO.class);
        ILoanRegDao regDao = daoFactory.getDao(ILoanRegDao.class);
        loanRegDOS.forEach(it->{
            it.setLoanRegId(it.getBillNo());
            it.setProductSubCd(it.getProductCd());
            it.setLoanAction(LoanAction.A);
            it.setActionDate(LocalDate.now());
            it.setLoanRegStatus(LoanRegStatus.S);
            regDao.save(it);
        });
        List<LoanDO> loanBOList = DataFileUtil.readFileList(loanPath, LoanDO.class);
        loanBOList.forEach(it->it.setLoanRegId(it.getBillNo()));
        ILoanDao dao = daoFactory.getDao(ILoanDao.class);
        dao.saveAll(loanBOList);

        List<TermDO> termList = DataFileUtil.readFileList(termPath, TermDO.class);
        ITermDao termDao = daoFactory.getDao(ITermDao.class);
        termDao.saveAll(termList);
        List<TermDO> query = termDao.findTermList(loanBOList.get(0).getUid());
        System.out.println(query.size());

        ILedgerSeqDao seqDao = daoFactory.getDao(ILedgerSeqDao.class);
        loanBOList.stream().forEach(it -> {
            LedgerSeqDO seqDO = new LedgerSeqDO();
            seqDO.setUid(it.getUid());
            seqDO.setBillNo(it.getBillNo());
            seqDO.setEventId(0);
            seqDao.save(seqDO);
        });
    }
}
