package cn.caijiajia.hbloandeal.service.lendv4;

import cn.caijiajia.hbloandeal.bo.preloan.req.PreSchemeReq;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreSubmitReq;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreSureReq;
import cn.caijiajia.hbloandeal.domain.LendOperationRecord;
import cn.caijiajia.hbloandeal.domain.LendOperationRecordExample;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendReq;
import cn.caijiajia.hbloandeal.lend.v3.SecurityPreLendReq;
import cn.caijiajia.hbloandeal.mapper.LendOperationRecordMapper;
import cn.caijiajia.hbloandeal.util.StringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static cn.caijiajia.hbloandeal.common.constant.HbloandealConstants.SURE_LEND_EXCEPTION_LEND_OPERATION;

/**
 * 预借款操作日志异常管理
 *
 * @author gyk
 * @date 2023/06/26 15:19 PM
 */
@Slf4j
@Service
public class PreLendOperationExceptionRecordService {

    @Autowired
    private LendOperationRecordMapper lendOperationRecordMapper;

    @Autowired
    private PreLendOperationRecordService preLendOperationRecordService;


    /**
     * 初始化记录借款第一步
     *
     * @param jsonString 借款第一步参数
     * @param startTime  起始时间
     * @param uid        用户编码
     * @param code       异常码
     * @param desc       异常描述
     */
    public void initExceptionRecord(String jsonString, long startTime, String uid, String code, String desc) {
        try{
            LendOperationRecord record = preLendOperationRecordService.initBuild(jsonString, startTime, uid);
            record.setReasonCode(code);
            record.setReasonDesc(StringUtil.subString(desc));
            lendOperationRecordMapper.insertSelective(record);
        }catch (Exception e){
            log.info("预借款操作日志异常管理-初始化记录借款第一步异常:{}",JSON.toJSONString(e));
        }
    }

    /**
     * 记录借款试算第二步
     *
     * @param jsonString 借款第二步参数
     * @param startTime  起始时间
     * @param code       异常码
     * @param desc       异常描述
     */
    public void trialExceptionRecord(String jsonString, long startTime, String code, String desc) {
        try{
            PreSchemeReq req = JSONObject.parseObject(jsonString, PreSchemeReq.class);
            LendOperationRecord originalRecord = preLendOperationRecordService.queryRecord(req.getLoanLifeToken());
            if (Objects.nonNull(originalRecord)) {
                LendOperationRecord sourceRecord = new LendOperationRecord();
                Integer schemeStepFrequency = originalRecord.getSchemeStepFrequency();
                if (null != schemeStepFrequency) {
                    sourceRecord.setSchemeStepFrequency(schemeStepFrequency + 1);
                } else {
                    sourceRecord.setSchemeStepFrequency(1);
                }
                sourceRecord.setSchemeStepTime(Integer.parseInt(String.valueOf(System.currentTimeMillis() - startTime)));
                sourceRecord.setAmount(req.getLendAmount());
                sourceRecord.setStage(req.getStage());
                sourceRecord.setRepayWay(req.getRepaymentWayType());
                sourceRecord.setReasonCode(code);
                sourceRecord.setReasonDesc(StringUtil.subString(desc));
                LendOperationRecordExample example = new LendOperationRecordExample();
                example.createCriteria().andLoanLifeTokenEqualTo(req.getLoanLifeToken());
                lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
            }
        }catch (Exception e){
            log.info("预借款操作日志异常管理-记录借款试算第二步异常:{}",JSON.toJSONString(e));
        }
    }

    /**
     * 记录借款提交第三步
     *
     * @param jsonString 借款第三步参数
     * @param code       异常码
     * @param desc       异常描述
     */
    public void submitExceptionRecord(String jsonString, String code, String desc) {
        try {
            PreSubmitReq req = JSONObject.parseObject(jsonString, PreSubmitReq.class);
            LendOperationRecord originalRecord = preLendOperationRecordService.queryRecord(req.getLoanLifeToken());
            if (Objects.nonNull(originalRecord)) {
                LendOperationRecord sourceRecord = new LendOperationRecord();
                Integer submitStepFrequency = originalRecord.getSubmitStepFrequency();
                if (null != submitStepFrequency) {
                    sourceRecord.setSubmitStepFrequency(submitStepFrequency + 1);
                } else {
                    sourceRecord.setSubmitStepFrequency(1);
                }
                sourceRecord.setReasonCode(code);
                sourceRecord.setReasonDesc(StringUtil.subString(desc));
                LendOperationRecordExample example = new LendOperationRecordExample();
                example.createCriteria().andLoanLifeTokenEqualTo(req.getLoanLifeToken());
                lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
            }
        }catch (Exception e){
            log.info("预借款操作日志异常管理-记录借款提交第三步异常:{}",JSON.toJSONString(e));
        }
    }

    /**
     * 记录借款确认第四步
     *
     * @param jsonString 借款第四步参数
     * @param code       异常码
     * @param desc       异常描述
     */
    public void sureExceptionRecord(String jsonString, String code, String desc) {
        try{
            PreSureReq req = JSONObject.parseObject(jsonString, PreSureReq.class);
            dealConfirmException(req.getLoanLifeToken(),code,desc);
        }catch (Exception e){
            log.info("预借款操作日志异常管理-记录借款确认第四步-new异常:{}",JSON.toJSONString(e));
        }
    }


    /**
     * 记录借款动码发送（借款1.0）
     *
     * @param jsonString 借款动码参数
     * @param code       异常码
     * @param desc       异常描述
     */
    public void sendVCodeExceptionRecord(String jsonString, String code, String desc) {
        try{
            VcodeSendReq req = JSONObject.parseObject(jsonString, VcodeSendReq.class);
            dealSendVCodeException(req.getLoanLifeToken(),code,desc);
        }catch (Exception e){
            log.info("借款操作日志异常管理-记录借款动码1.0发送异常:{}",JSON.toJSONString(e));
        }
    }

    /**
     * 记录借款反欺诈发送
     *
     * @param jsonString 借款动码参数
     * @param code       异常码
     * @param desc       异常描述
     */
    public void securityLendExceptionRecord(String jsonString, String code, String desc) {
        try{
            SecurityPreLendReq req = JSONObject.parseObject(jsonString, SecurityPreLendReq.class);
            LendOperationRecord originalRecord = preLendOperationRecordService.queryRecord(req.getLoanLifeToken());
            if (Objects.nonNull(originalRecord)) {
                LendOperationRecord sourceRecord = new LendOperationRecord();
                Integer securityStepFrequency = originalRecord.getSecurityStepFrequency();
                if (null != securityStepFrequency) {
                    sourceRecord.setSecurityStepFrequency(securityStepFrequency + 1);
                } else {
                    sourceRecord.setSecurityStepFrequency(1);
                }
                sourceRecord.setReasonCode(code);
                sourceRecord.setReasonDesc(StringUtil.subString(desc));
                LendOperationRecordExample example = new LendOperationRecordExample();
                example.createCriteria().andLoanLifeTokenEqualTo(req.getLoanLifeToken());
                lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
            }
        }catch (Exception e){
            log.info("预借款操作日志异常管理-记录借款反欺诈发送异常:{}",JSON.toJSONString(e));
        }
    }

    /**
     * 处理借款确认第四步
     *
     * @param loanLifeToken 借款生命周期
     */
    private void dealConfirmException(String loanLifeToken,String code,String desc) {
        LendOperationRecord originalRecord = preLendOperationRecordService.queryRecord(loanLifeToken);
        if (Objects.nonNull(originalRecord)) {
            LendOperationRecord sourceRecord = new LendOperationRecord();
            Integer sureEnterStepFrequency = originalRecord.getSureEnterStepFrequency();
            if (null != sureEnterStepFrequency) {
                sourceRecord.setSureEnterStepFrequency(sureEnterStepFrequency + 1);
            } else {
                sourceRecord.setSureEnterStepFrequency(1);
            }
            sourceRecord.setReasonCode(code);
            sourceRecord.setReasonDesc(StringUtil.subString(SURE_LEND_EXCEPTION_LEND_OPERATION + desc));
            LendOperationRecordExample example = new LendOperationRecordExample();
            example.createCriteria().andLoanLifeTokenEqualTo(loanLifeToken);
            lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
        }
    }

    /**
     * 处理借款发动码异常
     *
     * @param loanLifeToken 借款生命周期
     */
    private void dealSendVCodeException(String loanLifeToken,String code,String desc){
        LendOperationRecord originalRecord = preLendOperationRecordService.queryRecord(loanLifeToken);
        if (Objects.nonNull(originalRecord)) {
            LendOperationRecord sourceRecord = new LendOperationRecord();
            Integer vCodeStepFrequency = originalRecord.getVcodeStepFrequency();
            if (null != vCodeStepFrequency) {
                sourceRecord.setVcodeStepFrequency(vCodeStepFrequency + 1);
            } else {
                sourceRecord.setVcodeStepFrequency(1);
            }
            sourceRecord.setReasonCode(code);
            sourceRecord.setReasonDesc(StringUtil.subString(desc));
            LendOperationRecordExample example = new LendOperationRecordExample();
            example.createCriteria().andLoanLifeTokenEqualTo(loanLifeToken);
            lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
        }
    }
}
