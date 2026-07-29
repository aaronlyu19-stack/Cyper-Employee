package cn.caijiajia.repayengine.service.job;

import cn.caijiajia.bizflow.process.domain.BfExecution;
import cn.caijiajia.bizflow.process.domain.BfExecutionExample;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfExecutionMapper;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.repository.dto.TDeductBill;
import cn.caijiajia.repayengine.repository.dto.TDeductBillExample;
import cn.caijiajia.repayengine.repository.dto.TRepayApply;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyExample;
import cn.caijiajia.repayengine.repository.mapper.TDeductBillMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyMapper;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @description: 还款数据更新, 支持触发核心订单解锁
 * @author: wuqingwu
 * @create: 2023/11/27 15:51
 */
@Slf4j
@JobInfo(jobName = "repayDataUpdateJob")
//@RestController
//@RequestMapping("/job")
public class RepayDataUpdateJob extends JobExecutor {

    public static final String ERROR = "ERROR";
    @Autowired
    private TRepayApplyMapper repayApplyMapper;
    @Autowired
    private TDeductBillMapper deductBillMapper;
    @Autowired
    private LoanCoreRepayService loanCoreRepayService;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    private BfExecutionMapper bfExecutionMapper;

    @Override
    public JobResult execute(String externalData) {
        if(StringUtils.isBlank(externalData) ){
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "job执行参数不能为空");
        }
        RepayDataUpdateJob.JobParams jobParams = JSON.parseObject(externalData, RepayDataUpdateJob.JobParams.class);
        if(jobParams == null){
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "job执行参数不能为空");
        }
        try {
            doDeal(jobParams);

        } catch (Exception e){
            log.warn("repayDataUpdateJob执行异常,{}",e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
//    @RequestMapping("/dojob")
//    public void dojob(@RequestBody JobParams jobParams){
//        doDeal(jobParams);
//    }

    private void doDeal(JobParams jobParams) {
        //处理还款记录表
        if(CollectionUtils.isNotEmpty(jobParams.getUpdRepayApplyList())){
            jobParams.getUpdRepayApplyList().forEach(this::dealRepayApply);
        }
        //处理扣款记录表
        if(CollectionUtils.isNotEmpty(jobParams.getUpdDeductBillList())){
            jobParams.getUpdDeductBillList().forEach(this::dealDeductBill);
        }
        //处理核心解锁
        if(CollectionUtils.isNotEmpty(jobParams.getRepayAppplyNoList())){
            jobParams.getRepayAppplyNoList().stream().filter(StringUtils::isNotBlank).forEach(loanCoreRepayService::cancelRepayPlans);
        }

        //处理bf_flow_info表数据
        if(CollectionUtils.isNotEmpty(jobParams.getBfFlowList())){
            jobParams.getBfFlowList().stream().forEach(this::dealFlowInfo);
        }

        //处理bf_execution表数据
        if(CollectionUtils.isNotEmpty(jobParams.getBfExecutionList())){
            jobParams.getBfExecutionList().stream().forEach(this::dealExecution);
        }
    }



    private void dealDeductBill(DeductBill deductBill) {
        if(deductBill == null || StringUtils.isBlank(deductBill.getDeductBillNo())){
            return;
        }
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andDeductBillNoEqualTo(deductBill.getDeductBillNo());
        TDeductBill tDeductBill = new TDeductBill();
        if(deductBill.getDeductStatus() != null){
            tDeductBill.setDeductStatus(deductBill.getDeductStatus().name());
        }
        if(StringUtils.isNotBlank(deductBill.getDeductDesc())){
            tDeductBill.setDeductDesc(deductBill.getDeductDesc());
        }
        if(deductBill.getRealDeductAmount() != null){
            tDeductBill.setRealDeductAmount(deductBill.getRealDeductAmount());
        }
        deductBillMapper.updateByExampleSelective(tDeductBill,example);

    }

    private void dealRepayApply(RepayApply repayApply) {
        if(repayApply == null || StringUtils.isBlank(repayApply.getRepayApplyNo())){
            return;
        }
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApply.getRepayApplyNo());
        TRepayApply tRepayApply = new TRepayApply();
        if(repayApply.getRepayStatus() != null){
            tRepayApply.setRepayStatus(repayApply.getRepayStatus().name());
        }
        if(StringUtils.isNotBlank(repayApply.getStatusDesc())){
            tRepayApply.setStatusDesc(repayApply.getStatusDesc());
        }
        if(repayApply.getRepaySuccessAmount() != null){
            tRepayApply.setRepaySuccessAmount(repayApply.getRepaySuccessAmount());
        }
        if(repayApply.getRepayFailureAmount() != null){
            tRepayApply.setRepayFailureAmount(repayApply.getRepayFailureAmount());
        }
        repayApplyMapper.updateByExampleSelective(tRepayApply,example);
    }


    /**
     * bf_flow_info 表数据处理
     * @param bfFlowInfo 数据对象
     */
    private void dealFlowInfo(BfFlowInfo bfFlowInfo) {
        if(bfFlowInfo == null || StringUtils.isBlank(bfFlowInfo.getBizKey()) || StringUtils.isBlank(bfFlowInfo.getBizSerial())){
            return;
        }
        BfFlowInfo updBfFlowInfo = new BfFlowInfo();
        updBfFlowInfo.setExecStatus(ERROR);
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizKeyEqualTo(bfFlowInfo.getBizKey()).andBizSerialEqualTo(bfFlowInfo.getBizSerial());
        bfFlowInfoMapper.updateByExampleSelective(updBfFlowInfo,bfFlowInfoExample);
    }

    /**
     * bfExecution 表数据处理
     * @param bfExecution 数据对象
     */
    private void dealExecution(BfExecution bfExecution) {
        if(bfExecution == null || StringUtils.isBlank(bfExecution.getBizKey()) || StringUtils.isBlank(bfExecution.getBizSerial())){
            return;
        }
        BfExecution updBfExecution = new BfExecution();
        updBfExecution.setStatus(ERROR);
        BfExecutionExample bfExecutionExample = new BfExecutionExample();
        bfExecutionExample.createCriteria().andBizKeyEqualTo(bfExecution.getBizKey()).andBizSerialEqualTo(bfExecution.getBizSerial());
        bfExecutionMapper.updateByExampleSelective(updBfExecution,bfExecutionExample);
    }





    @Getter
    @Setter
    protected static class JobParams {
        /**
         * 还款申请表更新数据，以repayApplyNo为条件，支持更新字段有 repayStatus、statusDesc、repaySuccessAmount、repayFailureAmount
         */
        private List<RepayApply> updRepayApplyList;
        /**
         * 扣款单表更新数据，以deductBillNo为条件，支持更新字段有 deductStatus、deductDesc、realDeductAmount
         */
        private List<DeductBill> updDeductBillList;
        /**
         * 核心解锁流水号
         */
        private List<String> repayAppplyNoList;

        /**
         * bf_flow_info 置为error的流水号
         */
        private List<BfFlowInfo> bfFlowList;

        /**
         * bf_execution 置为error的流水号
         */
        private List<BfExecution> bfExecutionList;


    }
}
