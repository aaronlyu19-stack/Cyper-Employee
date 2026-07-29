package cn.caijiajia.hbloandeal.service.lendv4;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.enums.ConfirmLendNextStep;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.domain.LendOperationRecord;
import cn.caijiajia.hbloandeal.domain.LendOperationRecordExample;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2RespForClient;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.*;
import cn.caijiajia.hbloandeal.mapper.LendOperationRecordMapper;
import cn.caijiajia.hbloandeal.util.StringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 借款操作日志管理
 *
 * @author gyk
 * @date 2023/03/14 10:48 AM
 */
@Slf4j
@Service
public class LendOperationRecordService {

    @Autowired
    private LendOperationRecordMapper lendOperationRecordMapper;

    /**
     * 初始化记录借款第一步
     *
     * @param jsonString 借款第一步参数
     * @param startTime  起始时间
     * @param uid        用户编码
     * @param result     借款第一步返回
     */
    public void initRecord(String jsonString, long startTime, String uid, Object result) {
        try {
            TryLendV2Req req = JSONObject.parseObject(jsonString, TryLendV2Req.class);
            if (BooleanUtils.isTrue(req.getCacheResp())) {
                return;
            }
            LendOperationRecord record = initBuild(req, startTime, uid);
            if (Objects.nonNull(result)) {
                TryLendV2Resp tryLendV2Resp = JSON.parseObject(JSON.toJSONString(result, SerializerFeature.DisableCircularReferenceDetect), TryLendV2Resp.class);
                if (StringUtil.isNotEmpty(tryLendV2Resp.getReasonCode())) {
                    record.setReasonCode(tryLendV2Resp.getReasonCode());
                }
                if (StringUtil.isNotEmpty(tryLendV2Resp.getReasonDesc())) {
                    record.setReasonDesc(StringUtil.subString(tryLendV2Resp.getReasonDesc()));
                }
            }
            lendOperationRecordMapper.insertSelective(record);
        } catch (Exception e) {
            log.info("借款操作日志管理-初始化记录借款第一步异常:{}", JSON.toJSONString(e));
        }
    }

    /**
     * 记录借款试算第二步
     *
     * @param jsonString 借款第二步参数
     * @param startTime  起始时间
     * @param result     借款第二步返回
     */
    public void trialRecord(String jsonString, long startTime, Object result) {
        try {
            TrialSchemeV2Req req = JSONObject.parseObject(jsonString, TrialSchemeV2Req.class);
            LendOperationRecord originalRecord = queryRecord(req.getLoanLifeToken());
            if (Objects.nonNull(originalRecord)) {
                LendOperationRecord sourceRecord = new LendOperationRecord();
                //获取原试算次数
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
                if (Objects.nonNull(result)) {
                    TrialSchemeV2RespForClient trialSchemeV2Resp = JSON.parseObject(JSON.toJSONString(result, SerializerFeature.DisableCircularReferenceDetect), TrialSchemeV2RespForClient.class);
                    sourceRecord.setBank(trialSchemeV2Resp.getBank());
                    sourceRecord.setAssetId(trialSchemeV2Resp.getAssetId());
                }
                sourceRecord.setSchemeStepCurrentDate(new Date());
                LendOperationRecordExample example = new LendOperationRecordExample();
                example.createCriteria().andLoanLifeTokenEqualTo(req.getLoanLifeToken());
                lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
            }
        } catch (Exception e) {
            log.info("借款操作日志管理-记录借款试算第二步异常:{}", JSON.toJSONString(e));
        }
    }

    /**
     * 记录借款提交第三步
     *
     * @param jsonString 借款第三步参数
     * @param result     借款第三步返回
     */
    public void submitRecord(String jsonString, Object result) {
        try {
            PreLendV2Req req = JSONObject.parseObject(jsonString, PreLendV2Req.class);
            LendOperationRecord originalRecord = queryRecord(req.getLoanLifeToken());
            if (Objects.nonNull(originalRecord)) {
                LendOperationRecord sourceRecord = new LendOperationRecord();
                //获取原试算次数
                Integer submitStepFrequency = originalRecord.getSubmitStepFrequency();
                if (null != submitStepFrequency) {
                    sourceRecord.setSubmitStepFrequency(submitStepFrequency + 1);
                } else {
                    sourceRecord.setSubmitStepFrequency(1);
                }
                if (Objects.nonNull(result)) {
                    PreLendV2Resp preLendV2Resp = JSON.parseObject(JSON.toJSONString(result, SerializerFeature.DisableCircularReferenceDetect), PreLendV2Resp.class);
                    if (StringUtil.isNotEmpty(preLendV2Resp.getReasonCode())) {
                        sourceRecord.setReasonCode(preLendV2Resp.getReasonCode());
                    }
                    if (StringUtil.isNotEmpty(preLendV2Resp.getReasonDesc())) {
                        sourceRecord.setReasonDesc(StringUtil.subString(preLendV2Resp.getReasonDesc()));
                    }
                }
                sourceRecord.setSubmitStepCurrentDate(new Date());
                LendOperationRecordExample example = new LendOperationRecordExample();
                example.createCriteria().andLoanLifeTokenEqualTo(req.getLoanLifeToken());
                lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
            }
        } catch (Exception e) {
            log.info("借款操作日志管理-记录借款提交第三步异常:{}", JSON.toJSONString(e));
        }
    }

    /**
     * 记录借款动码发送（借款2.0以上）
     *
     * @param jsonString 借款动码参数
     */
    public void sendVCodeRecord(String jsonString) {
        try {
            VcodeSendV2Req req = JSONObject.parseObject(jsonString, VcodeSendV2Req.class);
            dealSendVCode(req.getLoanLifeToken());
        } catch (Exception e) {
            log.info("借款操作日志管理-记录借款动码发送异常:{}", JSON.toJSONString(e));
        }
    }

    /**
     * 记录借款反欺诈发送
     *
     * @param jsonString 借款反欺诈参数
     * @param result     借款反欺诈返回
     */
    public void securityLendRecord(String jsonString, Object result) {
        try {
            SecurityLendReq req = JSONObject.parseObject(jsonString, SecurityLendReq.class);
            LendOperationRecord originalRecord = queryRecord(req.getLoanLifeToken());
            if (Objects.nonNull(originalRecord)) {
                LendOperationRecord sourceRecord = new LendOperationRecord();
                Integer securityStepFrequency = originalRecord.getSecurityStepFrequency();
                if (null != securityStepFrequency) {
                    sourceRecord.setSecurityStepFrequency(securityStepFrequency + 1);
                } else {
                    sourceRecord.setSecurityStepFrequency(1);
                }
                if (Objects.nonNull(result)) {
                    SecurityLendResp resp = JSON.parseObject(JSON.toJSONString(result, SerializerFeature.DisableCircularReferenceDetect), SecurityLendResp.class);
                    if (null != resp && ConfirmLendNextStep.CONFIRM_TOOLTIP.equals(resp.getNextStepInfo())) {
                        sourceRecord.setReasonCode(String.valueOf(320000));
                        sourceRecord.setReasonDesc(StringUtil.subString(resp.getConfirmInfo().getMessage()));
                    }
                }
                sourceRecord.setSecurityStepCurrentDate(new Date());
                LendOperationRecordExample example = new LendOperationRecordExample();
                example.createCriteria().andLoanLifeTokenEqualTo(req.getLoanLifeToken());
                lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
            }
        } catch (Exception e) {
            log.info("借款操作日志管理-记录借款反欺诈发送异常:{}", JSON.toJSONString(e));
        }
    }

    /**
     * 记录进入借款确认第四步-new
     *
     * @param jsonString 借款第四步参数
     * @param result     借款第四步返回
     */
    public void sureRecord(String jsonString, Object result) {
        try {
            ConfirmLendV3Req req = JSONObject.parseObject(jsonString, ConfirmLendV3Req.class);
            String reasonCode = "";
            String reasonDesc = "";
            if (Objects.nonNull(result)) {
                ConfirmLendV3Resp confirmLendV3Resp = JSON.parseObject(JSON.toJSONString(result, SerializerFeature.DisableCircularReferenceDetect), ConfirmLendV3Resp.class);
                reasonCode = confirmLendV3Resp.getReasonCode();
                if (StringUtil.isNotEmpty(confirmLendV3Resp.getReasonDesc())) {
                    reasonDesc = StringUtil.subString(confirmLendV3Resp.getReasonDesc());
                }
            }
            dealEnterConfirm(req.getLoanLifeToken(), reasonCode, reasonDesc);
        } catch (Exception e) {
            log.info("借款操作日志管理-记录借款确认第四步-new异常:{}", JSON.toJSONString(e));
        }
    }

    /**
     * 记录进入借款确认第四步
     *
     * @param jsonString 借款第四步参数
     * @param result     借款第四步返回
     */
    public void confirmRecord(String jsonString, Object result) {
        try {
            ConfirmLendV2Req req = JSONObject.parseObject(jsonString, ConfirmLendV2Req.class);
            String reasonCode = "";
            String reasonDesc = "";
            if (Objects.nonNull(result)) {
                ConfirmLendV2Resp confirmLendV2Resp = JSON.parseObject(JSON.toJSONString(result, SerializerFeature.DisableCircularReferenceDetect), ConfirmLendV2Resp.class);
                reasonCode = confirmLendV2Resp.getReasonCode();
                if (StringUtil.isNotEmpty(confirmLendV2Resp.getReasonDesc())) {
                    reasonDesc = StringUtil.subString(confirmLendV2Resp.getReasonDesc());
                }
            }
            dealEnterConfirm(req.getLoanLifeToken(), reasonCode, reasonDesc);
        } catch (Exception e) {
            log.info("借款操作日志管理-记录借款确认第四步-old异常:{}", JSON.toJSONString(e));
        }
    }

    /**
     * 查询借款操作日志
     *
     * @param loanLifeToken 借款生命周期
     * @return 借款操作日志
     */
    public LendOperationRecord queryRecord(String loanLifeToken) {
        if (StringUtil.isNullOrEmpty(loanLifeToken)) {
            return null;
        }
        LendOperationRecordExample example = new LendOperationRecordExample();
        example.createCriteria().andLoanLifeTokenEqualTo(loanLifeToken);
        List<LendOperationRecord> lendOperationRecords = lendOperationRecordMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(lendOperationRecords)) {
            return lendOperationRecords.get(0);
        }
        return null;
    }

    /**
     * 初始化借款
     *
     * @param req       借款trylend参数
     * @param startTime 起始时间
     * @param uid       用户编码
     * @return 借款操作日志
     */
    public LendOperationRecord initBuild(TryLendV2Req req, long startTime, String uid) {
        LendTypeEnum lendType = req.getLendType();
        LendSchemeSceneEnum scene = req.getScene();
        LendOperationRecord record = new LendOperationRecord();
        record.setUid(uid);
        record.setCjjId(ParameterThreadLocal.getCjjId());
        record.setOsType(ParameterThreadLocal.getOs());
        record.setInnerVersion(String.valueOf(ParameterThreadLocal.getIv()));
        record.setBorrowVersion(String.valueOf(ParameterThreadLocal.getBorrowVersion()));
        record.setChannel(ParameterThreadLocal.getRequestChannel());
        record.setLoanLifeToken(req.getLoanLifeToken());
        record.setAccountType(req.getAccountType());
        record.setLendType(lendType == null ? "LOAN" : lendType.name());
        record.setLendScene(null == scene ? "主营借款" : scene.getDescription());
        record.setTryStepFrequency(1);
        record.setTryStepTime(Integer.parseInt(String.valueOf(System.currentTimeMillis() - startTime)));
        record.setBizType(req.getBizType());
        record.setTryStepCurrentDate(new Date());
        return record;
    }

    /**
     * 处理借款确认第四步
     *
     * @param loanLifeToken 借款生命周期
     */
    public void dealConfirm(String loanLifeToken) {
        LendOperationRecord originalRecord = queryRecord(loanLifeToken);
        if (Objects.nonNull(originalRecord)) {
            LendOperationRecord sourceRecord = new LendOperationRecord();
            //获取原试算次数
            Integer sureStepFrequency = originalRecord.getSureStepFrequency();
            if (null != sureStepFrequency) {
                sourceRecord.setSureStepFrequency(sureStepFrequency + 1);
            } else {
                sourceRecord.setSureStepFrequency(1);
            }
            sourceRecord.setSureStepCurrentDate(new Date());
            LendOperationRecordExample example = new LendOperationRecordExample();
            example.createCriteria().andLoanLifeTokenEqualTo(loanLifeToken);
            lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
        }
    }

    /**
     * 处理借款发动码
     *
     * @param loanLifeToken 借款生命周期
     */
    private void dealSendVCode(String loanLifeToken) {
        LendOperationRecord originalRecord = queryRecord(loanLifeToken);
        if (Objects.nonNull(originalRecord)) {
            LendOperationRecord sourceRecord = new LendOperationRecord();
            Integer vCodeStepFrequency = originalRecord.getVcodeStepFrequency();
            if (null != vCodeStepFrequency) {
                sourceRecord.setVcodeStepFrequency(vCodeStepFrequency + 1);
            } else {
                sourceRecord.setVcodeStepFrequency(1);
            }
            sourceRecord.setVcodeStepCurrentDate(new Date());
            LendOperationRecordExample example = new LendOperationRecordExample();
            example.createCriteria().andLoanLifeTokenEqualTo(loanLifeToken);
            lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
        }
    }


    /**
     * 极速借款第一步初始化
     *
     * @param tryLendV2Req  借款第一步参数
     * @param tryLendV2Resp 借款第一步返回
     * @param startTime     开始时间
     */
    public void convenientTryInitRecord(TryLendV2Req tryLendV2Req, TryLendV2Resp tryLendV2Resp, long startTime) {
        try {
            LendTypeEnum lendType = tryLendV2Req.getLendType();
            LendSchemeSceneEnum scene = tryLendV2Req.getScene();
            LendOperationRecord record = new LendOperationRecord();
            record.setUid(tryLendV2Req.getUid());
            record.setCjjId(ParameterThreadLocal.getCjjId());
            record.setOsType(ParameterThreadLocal.getOs());
            record.setInnerVersion(String.valueOf(ParameterThreadLocal.getIv()));
            record.setBorrowVersion(String.valueOf(ParameterThreadLocal.getBorrowVersion()));
            record.setChannel(ParameterThreadLocal.getRequestChannel());
            record.setLoanLifeToken(tryLendV2Req.getLoanLifeToken());
            record.setAccountType(tryLendV2Req.getAccountType());
            record.setLendType(lendType == null ? "LOAN" : lendType.name());
            record.setLendScene(null == scene ? "主营借款" : scene.getDescription());
            record.setTryStepFrequency(1);
            record.setBizType(tryLendV2Req.getBizType());
            record.setTryStepTime(Integer.parseInt(String.valueOf(System.currentTimeMillis() - startTime)));
            if (null != tryLendV2Resp) {
                if (StringUtil.isNotEmpty(tryLendV2Resp.getReasonCode())) {
                    record.setReasonCode(tryLendV2Resp.getReasonCode());
                }
                if (StringUtil.isNotEmpty(tryLendV2Resp.getReasonDesc())) {
                    record.setReasonDesc(StringUtil.subString(tryLendV2Resp.getReasonDesc()));
                }
            }
            lendOperationRecordMapper.insertSelective(record);
        } catch (Exception e) {
            log.info("借款操作日志管理-记录极速借款第一步初始化发送异常:{}", JSON.toJSONString(e));
        }
    }

    /**
     * 极速借款试算第二步记录
     *
     * @param req       借款第二步参数
     * @param startTime 起始时间
     */
    public void convenientTrialRecord(TrialSchemeV2Req req, TrialSchemeV2RespForClient respForClient, long startTime) {
        try {
            LendOperationRecord originalRecord = queryRecord(req.getLoanLifeToken());
            if (Objects.nonNull(originalRecord)) {
                LendOperationRecord sourceRecord = new LendOperationRecord();
                //获取原试算次数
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
                if (Objects.nonNull(respForClient)) {
                    sourceRecord.setBank(respForClient.getBank());
                    sourceRecord.setAssetId(respForClient.getAssetId());
                }
                LendOperationRecordExample example = new LendOperationRecordExample();
                example.createCriteria().andLoanLifeTokenEqualTo(req.getLoanLifeToken());
                lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
            }
        } catch (Exception e) {
            log.info("借款操作日志管理-极速借款试算第二步记录异常:{}", JSON.toJSONString(e));
        }
    }

    /**
     * 获取借款操作日志记录列表
     *
     * @param uid           用户编码
     * @param loanLifeToken 借款生命周期
     * @param startTime     起始时间
     * @param endTime       截止时间
     * @return 借款操作日志记录列表
     */
    public List<LendOperationRecord> queryLendOperation(String uid, String loanLifeToken, Long startTime, Long endTime) {
        if (StringUtil.isNullOrEmpty(uid) && StringUtil.isNullOrEmpty(loanLifeToken)) {
            return null;
        }
        LendOperationRecordExample example = new LendOperationRecordExample();
        LendOperationRecordExample.Criteria criteria = example.createCriteria();
        if (StringUtil.isNotEmpty(uid)) {
            criteria.andUidEqualTo(uid);
        }
        if (StringUtil.isNotEmpty(loanLifeToken)) {
            criteria.andLoanLifeTokenEqualTo(loanLifeToken);
        }
        if (null != startTime && null != endTime) {
            criteria.andUpdatedAtBetween(new Date(startTime), new Date(endTime));
        }
        return lendOperationRecordMapper.selectByExample(example);
    }

    /**
     * 进入借款确认第四步
     *
     * @param loanLifeToken 借款生命周期
     * @param reasonCode    错误码
     * @param reasonDesc    错误描述
     */
    public void dealEnterConfirm(String loanLifeToken, String reasonCode, String reasonDesc) {
        LendOperationRecord originalRecord = queryRecord(loanLifeToken);
        if (Objects.nonNull(originalRecord)) {
            LendOperationRecord sourceRecord = new LendOperationRecord();
            //获取原试算次数
            Integer sureEnterStepFrequency = originalRecord.getSureEnterStepFrequency();
            if (null != sureEnterStepFrequency) {
                sourceRecord.setSureEnterStepFrequency(sureEnterStepFrequency + 1);
            } else {
                sourceRecord.setSureEnterStepFrequency(1);
            }
            if (StringUtils.isNotBlank(reasonCode)) {
                sourceRecord.setReasonCode(reasonCode);
            }
            if (StringUtils.isNotBlank(reasonDesc)) {
                sourceRecord.setReasonDesc(reasonDesc);
            }
            LendOperationRecordExample example = new LendOperationRecordExample();
            example.createCriteria().andLoanLifeTokenEqualTo(loanLifeToken);
            lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
        }
    }
}
