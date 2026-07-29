package cn.sunline.cls.own.batch.logmonitor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @program: cls-parent
 * @description:
 * @author: moruihai
 * @create: 2023-03-21 15:58
 **/

@Service
public class CutDayAutoFixService {

    @Autowired
    private JdbcOperations jdbcTemplate;

    /**
     * 修复执行中的数据
     * @param jobExecutionId
     */
    @Transactional(rollbackFor = RuntimeException.class)
    public void updateData(Long jobExecutionId){
        Object[] args = {jobExecutionId};
        updateJobExecutionStatusNotCompeted(args);
        updateJobExecutionExitCodeNotCompeted(args);
        updateJobExecutionEndTimeNotCompeted(args);
        updateStepExecutionStatusNotCompeted(args);
        updateStepExecutionExitCodeNotCompeted(args);
        updateStepExecutionEndTimeNotCompeted(args);
    }

    /**
     * 修复执行中的数据
     * @param jobExecutionId
     */
    @Transactional(rollbackFor = RuntimeException.class)
    public void fixDailyJobStatus(Long jobExecutionId,
                                  Long instId){
        Object[] args = {jobExecutionId};
        updateJobExecutionStatusNotCompeted(args);
        updateJobExecutionExitCodeNotCompeted(args);
        updateJobExecutionEndTimeNotCompeted(args);
        updateStepExecutionStatusNotCompeted(args);
        updateStepExecutionExitCodeNotCompeted(args);
        updateStepExecutionEndTimeNotCompeted(args);
        Object[] args2 = {instId};
        updateJobStatusFailed(args2);
    }

    /**
     * 修复异常数据
     * @param instanceId
     */
    @Transactional(rollbackFor = RuntimeException.class)
    public void fixExceptionJobStatus(Long instanceId){
        Object[] args = {instanceId};
        updateJobStatusCompleted(args);
    }

    /**
     * 判断执行状态终态
     * @param jobExecutionId
     * @return
     */
    public boolean judgeJobExecutionStatusFinal(Long jobExecutionId){
        Object[] args = {jobExecutionId};
        return queryJobExecutionAllFinalStatus(args) + queryStepExecutionAllFinalStatus(args) >0? false : true;

    }
    private void updateJobExecutionStatusNotCompeted(Object[] args){
        jdbcTemplate.update("UPDATE KB_JOB_EXECUTION A SET A.STATUS = 'FAILED', A.EXIT_CODE = 'FAILED' WHERE A.JOB_EXECUTION_ID=? AND A.STATUS != 'COMPLETED'", args);

    }

    private void updateJobExecutionExitCodeNotCompeted(Object[] args){
        jdbcTemplate.update("UPDATE KB_JOB_EXECUTION A SET A.STATUS = 'FAILED', A.EXIT_CODE = 'FAILED' WHERE A.JOB_EXECUTION_ID=? AND A.EXIT_CODE != 'COMPLETED'", args);

    }

    private void updateJobExecutionEndTimeNotCompeted(Object[] args){
        jdbcTemplate.update("UPDATE KB_JOB_EXECUTION A SET A.END_TIME = now() WHERE A.END_TIME IS NULL AND A.JOB_EXECUTION_ID=? ", args);

    }

    private void updateStepExecutionStatusNotCompeted(Object[] args){

        jdbcTemplate.update("UPDATE KB_STEP_EXECUTION B SET B.STATUS = 'FAILED', B.EXIT_CODE = 'FAILED' WHERE B.JOB_EXECUTION_ID=? AND B.STATUS != 'COMPLETED'", args);

    }

    private void updateStepExecutionExitCodeNotCompeted(Object[] args){
        jdbcTemplate.update("UPDATE KB_STEP_EXECUTION B SET B.STATUS = 'FAILED', B.EXIT_CODE = 'FAILED' WHERE B.JOB_EXECUTION_ID=? AND B.EXIT_CODE != 'COMPLETED'", args);


    }

    private void updateStepExecutionEndTimeNotCompeted(Object[] args){
        jdbcTemplate.update("UPDATE KB_STEP_EXECUTION B SET B.END_TIME = now() WHERE B.END_TIME IS NULL AND B.JOB_EXECUTION_ID=?", args);
    }

    /**
     * 更新任务执行状态为失败
     * @param args 任务执行id
     */
    private void updateJobStatusFailed(Object[] args){
        jdbcTemplate.update("update kb_batch_inst set job_status = 'FAILED' where batch_inst_id = ?", args);
    }

    private int queryJobExecutionAllFinalStatus(Object[] args){
        return jdbcTemplate.queryForObject("select count(1) from KB_JOB_EXECUTION where JOB_EXECUTION_ID=? AND (STATUS not in ('COMPLETED','FAILED') or EXIT_CODE not in ('COMPLETED','FAILED') or END_TIME IS NULL)", args,Integer.class);
    }

    private int queryStepExecutionAllFinalStatus(Object[] args){
        return jdbcTemplate.queryForObject("select count(1) from KB_STEP_EXECUTION where JOB_EXECUTION_ID=? AND (STATUS not in ('COMPLETED','FAILED') or EXIT_CODE not in ('COMPLETED','FAILED') or END_TIME IS NULL)", args, Integer.class);
    }

    /**
     * 更新任务执行状态为完成
     * @param args 任务执行id
     */
    private void updateJobStatusCompleted(Object[] args){
        jdbcTemplate.update("update kb_batch_inst set job_status = 'COMPLETED' where batch_inst_id = ?", args);
    }

}
