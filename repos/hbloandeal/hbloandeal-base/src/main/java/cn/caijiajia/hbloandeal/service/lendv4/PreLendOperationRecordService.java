package cn.caijiajia.hbloandeal.service.lendv4;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreSchemeReq;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreSubmitReq;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreSureReq;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreTryLendReq;
import cn.caijiajia.hbloandeal.domain.LendOperationRecord;
import cn.caijiajia.hbloandeal.domain.LendOperationRecordExample;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendReq;
import cn.caijiajia.hbloandeal.lend.v3.SecurityPreLendReq;
import cn.caijiajia.hbloandeal.mapper.LendOperationRecordMapper;
import cn.caijiajia.hbloandeal.util.StringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 预借款操作日志管理
 *
 * @author gyk
 * @date 2023/06/26 15:13 PM
 */
@Slf4j
@Service
public class PreLendOperationRecordService {

    @Autowired
    private LendOperationRecordMapper lendOperationRecordMapper;

    /**
     * 初始化记录借款第一步
     *
     * @param jsonString 借款第一步参数
     * @param startTime  起始时间
     * @param uid        用户编码
     */
    public void initRecord(String jsonString, long startTime, String uid) {
        try {
            LendOperationRecord record = initBuild(jsonString, startTime, uid);
            lendOperationRecordMapper.insertSelective(record);
        } catch (Exception e) {
            log.info("预借款操作日志管理-初始化记录借款第一步异常:{}", JSON.toJSONString(e));
        }
    }

    /**
     * 记录借款试算第二步
     *
     * @param jsonString 借款第二步参数
     * @param startTime  起始时间
     */
    public void trialRecord(String jsonString, long startTime) {
        try {
            PreSchemeReq req = JSONObject.parseObject(jsonString, PreSchemeReq.class);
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
                sourceRecord.setSchemeStepCurrentDate(new Date());
                LendOperationRecordExample example = new LendOperationRecordExample();
                example.createCriteria().andLoanLifeTokenEqualTo(req.getLoanLifeToken());
                lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
            }
        } catch (Exception e) {
            log.info("预借款操作日志管理-记录借款试算第二步异常:{}", JSON.toJSONString(e));
        }
    }

    /**
     * 记录借款提交第三步
     *
     * @param jsonString 借款第三步参数
     */
    public void submitRecord(String jsonString) {
        try {
            PreSubmitReq req = JSONObject.parseObject(jsonString, PreSubmitReq.class);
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
                sourceRecord.setSubmitStepCurrentDate(new Date());
                LendOperationRecordExample example = new LendOperationRecordExample();
                example.createCriteria().andLoanLifeTokenEqualTo(req.getLoanLifeToken());
                lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
            }
        } catch (Exception e) {
            log.info("预借款操作日志管理-记录借款提交第三步异常:{}", JSON.toJSONString(e));
        }
    }

    /**
     * 记录借款动码发送
     *
     * @param jsonString 借款动码参数
     */
    public void sendVCodeRecord(String jsonString) {
        try {
            VcodeSendReq req = JSONObject.parseObject(jsonString, VcodeSendReq.class);
            dealSendVCode(req.getLoanLifeToken());
        } catch (Exception e) {
            log.info("预借款操作日志管理-记录借款动码发送异常:{}", JSON.toJSONString(e));
        }
    }

    /**
     * 记录借款反欺诈发送
     *
     * @param jsonString 借款反欺诈参数
     */
    public void securityLendRecord(String jsonString) {
        try {
            SecurityPreLendReq req = JSONObject.parseObject(jsonString, SecurityPreLendReq.class);
            LendOperationRecord originalRecord = queryRecord(req.getLoanLifeToken());
            if (Objects.nonNull(originalRecord)) {
                LendOperationRecord sourceRecord = new LendOperationRecord();
                Integer securityStepFrequency = originalRecord.getSecurityStepFrequency();
                if (null != securityStepFrequency) {
                    sourceRecord.setSecurityStepFrequency(securityStepFrequency + 1);
                } else {
                    sourceRecord.setSecurityStepFrequency(1);
                }
                sourceRecord.setSecurityStepCurrentDate(new Date());
                LendOperationRecordExample example = new LendOperationRecordExample();
                example.createCriteria().andLoanLifeTokenEqualTo(req.getLoanLifeToken());
                lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
            }
        } catch (Exception e) {
            log.info("预借款操作日志管理-记录借款反欺诈发送异常:{}", JSON.toJSONString(e));
        }
    }

    /**
     * 记录进入借款确认第四步
     *
     * @param jsonString 借款第四步参数
     */
    public void sureRecord(String jsonString) {
        try {
            PreSureReq req = JSONObject.parseObject(jsonString, PreSureReq.class);
            dealEnterConfirm(req.getLoanLifeToken());
        } catch (Exception e) {
            log.info("预借款操作日志管理-记录借款确认第四步-new异常:{}", JSON.toJSONString(e));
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
     * @param jsonString 借款第一步参数
     * @param startTime  起始时间
     * @param uid        用户编码
     * @return 借款操作日志
     */
    public LendOperationRecord initBuild(String jsonString, long startTime, String uid) {
        PreTryLendReq req = JSONObject.parseObject(jsonString, PreTryLendReq.class);
        String lendType = req.getLendType();
        LendOperationRecord record = new LendOperationRecord();
        record.setUid(uid);
        record.setCjjId(ParameterThreadLocal.getCjjId());
        record.setOsType(ParameterThreadLocal.getOs());
        record.setInnerVersion(String.valueOf(ParameterThreadLocal.getIv()));
        record.setBorrowVersion(String.valueOf(ParameterThreadLocal.getBorrowVersion()));
        record.setChannel(ParameterThreadLocal.getRequestChannel());
        record.setLoanLifeToken(req.getLoanLifeToken());
        record.setAccountType(req.getAccountType());
        record.setLendType(lendType == null ? "PRELOAN" : lendType);
        record.setLendScene("预借款");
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
     * 更新异常描述
     * @param loanLifeToken 借款生命周期
     * @param msg           异常描述
     * @param code          异常码
     */
    public void updateMessageAndCode(String loanLifeToken, String msg, String code) {
        try {
            LendOperationRecord originalRecord = queryRecord(loanLifeToken);
            if (Objects.nonNull(originalRecord)) {
                LendOperationRecord sourceRecord = new LendOperationRecord();
                sourceRecord.setReasonCode(code);
                sourceRecord.setReasonDesc(msg);
                LendOperationRecordExample example = new LendOperationRecordExample();
                example.createCriteria().andLoanLifeTokenEqualTo(loanLifeToken);
                lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
            }
        } catch (Exception e) {
            log.error("预借款流程更新描述异常", e);
        }
    }

    /**
     * 处理进入借款确认第四步
     *
     * @param loanLifeToken 借款生命周期
     */
    public void dealEnterConfirm(String loanLifeToken) {
        LendOperationRecord originalRecord = queryRecord(loanLifeToken);
        if (Objects.nonNull(originalRecord)) {
            LendOperationRecord sourceRecord = new LendOperationRecord();
            //获取原次数
            Integer sureEnterStepFrequency = originalRecord.getSureEnterStepFrequency();
            if (null != sureEnterStepFrequency) {
                sourceRecord.setSureEnterStepFrequency(sureEnterStepFrequency + 1);
            } else {
                sourceRecord.setSureEnterStepFrequency(1);
            }
            sourceRecord.setSureStepCurrentDate(new Date());
            LendOperationRecordExample example = new LendOperationRecordExample();
            example.createCriteria().andLoanLifeTokenEqualTo(loanLifeToken);
            lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
        }
    }

    /**
     * 更新资方和资产ID信息。
     * 该方法通过贷款生命周期令牌（loanLifeToken）查询相应的贷款操作记录，
     * 如果找到，则更新该记录的银行（bank）和资产ID（assetId）信息。
     *
     * @param loanLifeToken 贷款生命周期令牌，用于唯一标识一个贷款操作记录。
     * @param bank          新的银行名称。
     * @param assetId       新的资产ID。
     */
    public void updateBankAndAssetId(String loanLifeToken, String bank, String assetId) {
        // 根据loanLifeToken查询原始记录
        LendOperationRecord originalRecord = queryRecord(loanLifeToken);
        // 如果查询结果非空，则进行更新操作
        if (Objects.nonNull(originalRecord)) {
            // 创建一个新的记录对象，用于设置新的银行和资产ID值
            LendOperationRecord sourceRecord = new LendOperationRecord();
            sourceRecord.setBank(bank);
            sourceRecord.setAssetId(assetId);

            // 构建查询条件，指定更新的记录是loanLifeToken匹配的记录
            LendOperationRecordExample example = new LendOperationRecordExample();
            example.createCriteria().andLoanLifeTokenEqualTo(loanLifeToken);

            // 根据查询条件更新相应的记录的银行和资产ID
            lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
        }
    }

    /**
     * 更新操作流程日志 - 根据消息
     * <p>
     * 本方法用于更新特定借款生命周期内的操作记录。特别是，在预借款流程的第四步，
     * 借款确认生成订单后，会根据LE（Lending Engine）同步的数据更新操作记录的次数。
     *
     * @param loanLifeToken 借款生命周期的标识符，用于定位特定借款流程的操作记录。
     * @param sourceRecord  来源记录，包含了需要更新到数据库的操作记录信息。
     */
    public void updatePreLoanOperationMessage(String loanLifeToken, LendOperationRecord sourceRecord) {
        try {
            // 根据loanLifeToken查询原始记录
            LendOperationRecord originalRecord = queryRecord(loanLifeToken);
            if (Objects.nonNull(originalRecord)) {
                // 如果原始记录不为空，则进行更新逻辑处理
                // 更新预借款第四步确认生成订单后的次数
                if (null != originalRecord.getSureStepFrequency() && null != sourceRecord.getSureStepFrequency()) {
                    sourceRecord.setSureStepFrequency(originalRecord.getSureStepFrequency() + 1);
                }
                // 构造更新条件，并执行更新操作
                LendOperationRecordExample example = new LendOperationRecordExample();
                example.createCriteria().andLoanLifeTokenEqualTo(loanLifeToken);
                lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
            }
        } catch (Exception e) {
            // 捕获异常并记录错误信息
            log.error("预借款流程更新异常", e);
        }
    }

}
