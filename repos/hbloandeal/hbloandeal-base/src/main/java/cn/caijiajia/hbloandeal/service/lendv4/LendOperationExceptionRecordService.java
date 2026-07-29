package cn.caijiajia.hbloandeal.service.lendv4;

import cn.caijiajia.hbloandeal.domain.LendOperationRecord;
import cn.caijiajia.hbloandeal.domain.LendOperationRecordExample;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendReq;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.ConfirmLendV3Req;
import cn.caijiajia.hbloandeal.lend.v3.SecurityLendReq;
import cn.caijiajia.hbloandeal.mapper.LendOperationRecordMapper;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.trialScheme.LightTrialSchemeService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static cn.caijiajia.hbloandeal.common.constant.HbloandealConstants.SURE_LEND_EXCEPTION_LEND_OPERATION;

/**
 * 借款操作日志异常管理
 *
 * @author gyk
 * @date 2023/03/15 11:19 AM
 */
@Slf4j
@Service
public class LendOperationExceptionRecordService {

    @Autowired
    private LendOperationRecordMapper lendOperationRecordMapper;

    @Autowired
    private LendOperationRecordService lendOperationRecordService;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    LightTrialSchemeService lightTrialSchemeService;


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
            TryLendV2Req req = JSONObject.parseObject(jsonString, TryLendV2Req.class);
            LendOperationRecord record = lendOperationRecordService.initBuild(req, startTime, uid);
            record.setReasonCode(code);
            record.setReasonDesc(StringUtil.subString(desc));
            lendOperationRecordMapper.insertSelective(record);
        }catch (Exception e){
            log.info("借款操作日志异常管理-初始化记录借款第一步异常:{}",JSON.toJSONString(e));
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
            TrialSchemeV2Req req = JSONObject.parseObject(jsonString, TrialSchemeV2Req.class);
            LendOperationRecord originalRecord = lendOperationRecordService.queryRecord(req.getLoanLifeToken());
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
                // 异常场景下，尝试记录资方信息
                trialSchemeExceptionBankRecord(req, sourceRecord);
                LendOperationRecordExample example = new LendOperationRecordExample();
                example.createCriteria().andLoanLifeTokenEqualTo(req.getLoanLifeToken());
                lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
            }
        }catch (Exception e){
            log.info("借款操作日志异常管理-记录借款试算第二步异常:{}",JSON.toJSONString(e));
        }
    }

    /**
     * 试算方案异常时处理银行和资产ID记录
     * 根据请求中的不同条件获取银行和资产ID，并更新到操作记录中
     *
     * @param req          试算请求对象，包含试算相关参数
     * @param sourceRecord 操作记录对象，用于记录借贷操作详情
     */
    private void trialSchemeExceptionBankRecord(TrialSchemeV2Req req, LendOperationRecord sourceRecord) {
        try {
            // 若轻资产ID非空，则为轻资产情况
            if (StringUtil.isNotEmpty(req.getLightOfBankAndAssetId())) {
                // 通过轻资产ID获取对应的银行信息，并更新到操作记录中
                sourceRecord.setBank(lightTrialSchemeService.getAssetBank(req.getLightOfBankAndAssetId()));
                // 通过轻资产ID获取对应的资产ID，并更新到操作记录中
                sourceRecord.setAssetId(lightTrialSchemeService.getAssetId(req.getLightOfBankAndAssetId()));
            } else {
                // 获取试算V2信息
                TryLendV2Info tryLendV2Info = lendV2CacheService.getTryLendV2Info(req.getLoanLifeToken());
                // 如果试算V2信息非空
                if (null != tryLendV2Info) {
                    // 更新操作记录中的银行信息和资产ID
                    sourceRecord.setBank(tryLendV2Info.getBank());
                    sourceRecord.setAssetId(tryLendV2Info.getAssetId());
                }
            }
        } catch (Exception e) {
            // 异常处理：记录出现异常的贷款生命周期令牌
            log.info("dealExceptionBankRecord exception: loanLifeToken-{}", req.getLoanLifeToken());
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
            PreLendV2Req req = JSONObject.parseObject(jsonString, PreLendV2Req.class);
            LendOperationRecord originalRecord = lendOperationRecordService.queryRecord(req.getLoanLifeToken());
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
            log.info("借款操作日志异常管理-记录借款提交第三步异常:{}",JSON.toJSONString(e));
        }
    }

    /**
     * 记录借款确认第四步-new
     *
     * @param jsonString 借款第四步参数
     * @param code       异常码
     * @param desc       异常描述
     */
    public void sureExceptionRecord(String jsonString, String code, String desc) {
        try{
            ConfirmLendV3Req req = JSONObject.parseObject(jsonString, ConfirmLendV3Req.class);
            dealConfirmException(req.getLoanLifeToken(),code,desc);
        }catch (Exception e){
            log.info("借款操作日志异常管理-记录借款确认第四步-new异常:{}",JSON.toJSONString(e));
        }
    }

    /**
     * 记录借款确认第四步
     *
     * @param jsonString 借款第四步参数
     * @param code       异常码
     * @param desc       异常描述
     */
    public void confirmExceptionRecord(String jsonString, String code, String desc) {
        try{
            ConfirmLendV2Req req = JSONObject.parseObject(jsonString, ConfirmLendV2Req.class);
            dealConfirmException(req.getLoanLifeToken(),code,desc);
        }catch (Exception e){
            log.info("借款操作日志异常管理-记录借款确认第四步-old异常:{}",JSON.toJSONString(e));
        }
    }

    /**
     * 记录借款动码发送
     *
     * @param jsonString 借款动码参数
     * @param code       异常码
     * @param desc       异常描述
     */
    public void sendVCodeExceptionRecord(String jsonString, String code, String desc) {
        try{
            VcodeSendV2Req req = JSONObject.parseObject(jsonString, VcodeSendV2Req.class);
            // 尝试获取paymentengine原始报错信息
            log.info("借款操作日志表记录借款动码发送req:{}",JSON.toJSONString(req));
            String message = lendV2CacheService.queryPaymentEngineErrorMessage(req.getLoanLifeToken());
            if (StringUtil.isNotEmpty(message)){
                desc = message;
            }
            dealSendVCodeException(req.getLoanLifeToken(),code,desc);
        }catch (Exception e){
            log.info("借款操作日志异常管理-记录借款动码发送异常:{}",JSON.toJSONString(e));
        }
    }

    /**
     * 记录借款动码发送（借款1.0）
     *
     * @param jsonString 借款动码参数
     * @param code       异常码
     * @param desc       异常描述
     */
    public void sendVCodeExceptionOldRecord(String jsonString, String code, String desc) {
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
            SecurityLendReq req = JSONObject.parseObject(jsonString, SecurityLendReq.class);
            LendOperationRecord originalRecord = lendOperationRecordService.queryRecord(req.getLoanLifeToken());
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
            log.info("借款操作日志异常管理-记录借款反欺诈发送异常:{}",JSON.toJSONString(e));
        }
    }

    /**
     * 处理借款确认第四步
     *
     * @param loanLifeToken 借款生命周期
     */
    private void dealConfirmException(String loanLifeToken,String code,String desc) {
        LendOperationRecord originalRecord = lendOperationRecordService.queryRecord(loanLifeToken);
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
        LendOperationRecord originalRecord = lendOperationRecordService.queryRecord(loanLifeToken);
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
