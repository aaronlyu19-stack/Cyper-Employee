package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundcore.bo.common.ConfirmBindCardResult;
import cn.caijiajia.fundcore.bo.common.TryBindCardResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.domain.ValidationLogExample;
import cn.caijiajia.fundcore.enums.CardBindStatus;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.mapper.ValidationLogMapper;
import cn.caijiajia.fundcore.util.CopyObjectUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Supplier;


@Slf4j
@Service
public class ValidationLogService extends BaseDbService {

    @Autowired
    private ValidationLogMapper validationLogMapper;

    @Autowired
    private Configs configs;

    public ValidationLog queryValidationLogByExample(ValidationLogExample validationLogExample) {
        validationLogExample.setOrderByClause("id desc limit 1");
        List<ValidationLog> validationLogList = validationLogMapper.selectByExample(validationLogExample);
        if (CollectionUtils.isNotEmpty(validationLogList)) {
            return validationLogList.get(0);
        }
        return null;
    }

    /**
     * 查询签约卡记录信息
     *
     * @param uid    用户ID
     * @param cardNo 绑卡卡号
     * @param bank   绑卡银行
     * @return 绑卡信息
     */
    public ValidationLog queryValidationLog(String uid, String cardNo, String bank) {
        ValidationLogExample example = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(example).andUidEqualTo(uid).andCardNoEqualTo(cardNo).andBankInfoEqualTo(bank);
        List<ValidationLog> validationLogList = validationLogMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(validationLogList)) {
            return validationLogList.get(0);
        }
        return null;
    }

    /**
     * 当这边需要同步资方的协议编号时，在返回的validationLog中，处理以下两个字段
     * third_party_channel：当需要同步资方的协议编号时，存取资方的签约渠道，协议签约渠道，对应枚举值：BAOFOOPAY、ALLINPAY、KUAIQIANPAY、LIANLIANPAY
     * third_party_result：当需要同步资方的协议编号时，这边存资方的协议号
     * <p>
     * 更新签约卡记录表状态为成功
     *
     * @param validationLog
     * @param confirmBindCardResult
     */
    public void updateValidationLogStatusSuccess(ValidationLog validationLog, ConfirmBindCardResult confirmBindCardResult) {
        validationLog.setStatus(ValidationLogStatus.SUCCESS.toString());

        CopyObjectUtils.copy(confirmBindCardResult.getValidationLog(), validationLog);
        //资方分期乐在放款时需要使用cardIndex
        if (confirmBindCardResult.getCardIndex() != null) {
            validationLog.setThirdPartyChannel(String.valueOf(confirmBindCardResult.getCardIndex()));
        }
        //资方京东金条存储绑卡id
        if (confirmBindCardResult.getCardId() != null) {
            validationLog.setBankInfo(confirmBindCardResult.getCardId());
        }
        validationLogMapper.updateByPrimaryKeySelective(validationLog);
    }

    public void updateOtherCardFailed(List<ValidationLog> validationLogs) {

        if (CollectionUtils.isNotEmpty(validationLogs)) {
            List<Long> ids = Lists.transform(validationLogs, ValidationLog::getId);
            ValidationLogExample validationLogExample = new ValidationLogExample();
            initValidationLogExampleCriteria().apply(validationLogExample).andIdIn(ids);
            ValidationLog updateLog = new ValidationLog();
            updateLog.setStatus(ValidationLogStatus.FAILED.toString());
            validationLogMapper.updateByExampleSelective(updateLog, validationLogExample);
        }
    }

    public ValidationLog updateRepayAccountIfNecessary(ValidationLog validationLog, Supplier<Boolean> isChange) {
        if (validationLog.getStatus().equals(CardBindStatus.REPAY_BIND_SUCCESS.toString())) {
            return validationLog;
        }
        return getValidationLog(validationLog.getUid(), CardBindStatus.REPAY_BIND_SUCCESS);
    }

    public ValidationLog getValidationLog(String uid, CardBindStatus cardBindStatus) {
        ValidationLogExample validationLogExample = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(validationLogExample).andUidEqualTo(uid).andStatusEqualTo(cardBindStatus.toString());
        List<ValidationLog> validationLogs = validationLogMapper.selectByExample(validationLogExample);
        if (org.springframework.util.CollectionUtils.isEmpty(validationLogs)) {
            return null;
        } else {
            return validationLogs.get(0);
        }
    }

    public ValidationLog getValidationLogByBindStatus(String uid, String cardBindStatus) {
        ValidationLogExample validationLogExample = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(validationLogExample).andUidEqualTo(uid).andStatusEqualTo(cardBindStatus);
        validationLogExample.setOrderByClause("id limit 1");
        List<ValidationLog> validationLogs = validationLogMapper.selectByExample(validationLogExample);
        if (org.springframework.util.CollectionUtils.isEmpty(validationLogs)) {
            return null;
        } else {
            return validationLogs.get(0);
        }
    }

    public ValidationLog queryValidationLog(String uid, String cardNo) {
        ValidationLogExample example = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(example).andUidEqualTo(uid).andCardNoEqualTo(cardNo);
        List<ValidationLog> validationLogList = validationLogMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(validationLogList)) {
            return validationLogList.get(0);
        }
        return null;
    }

    public void insertOrUpdateValidationLog(TryBindCardReq tryBindCardReq, TryBindCardResult tryBindCardResult) {
        ValidationLog queryValidationLog = queryValidationLog(tryBindCardReq.getUid(), tryBindCardReq.getCardNo());
        String status = StatusEnum.PROCESS.name();
        if (BooleanUtils.isFalse(tryBindCardResult.getFundSend()) && YesNoEnum.YES.name().equals(configs.getTryBindDirectValid())) {
            status = StatusEnum.SUCCESS.name();
        }
        if (queryValidationLog == null) {
            ValidationLog source = new ValidationLog();
            source.setBankName(tryBindCardReq.getOpenBank());
            source.setCardNo(tryBindCardReq.getCardNo());
            source.setCardType(CardType.DEBIT.toString());
            source.setUid(tryBindCardReq.getUid());
            source.setMobile(tryBindCardReq.getUserMobile());
            source.setName(tryBindCardReq.getUserName());
            source.setCertificateNo(tryBindCardReq.getIdNumber());
            if (!Strings.isNullOrEmpty(tryBindCardResult.getApplyNo())) {
                source.setTransSerialNo(tryBindCardResult.getApplyNo());
            }
            // 短信验证id落库
            if (StringUtils.isNotBlank(tryBindCardResult.getAuthId())) {
                source.setMessage(tryBindCardResult.getAuthId());
            }
            // 绑卡提交阶段全部设置为PROCESS
            source.setStatus(status);
            //京东金条绑卡存储额外信息
            if (BankEnum.JDGOLDBAR.name().equals(tryBindCardReq.getBank())) {
                source.setBizCode(tryBindCardResult.getToken());
                source.setTransSerialNo(tryBindCardReq.getExtParam().get("requestNo").toString());
                source.setThirdPartyChannel(String.valueOf(tryBindCardResult.getApplyInfoId()));
            }
            // 稠州银行绑卡try申请流水号，存储到bizCode
            if (BankEnum.CZBANK.name().equals(tryBindCardReq.getBank())) {
                source.setBizCode(tryBindCardResult.getToken());
            }
            //苏宁银行，存储用户openid和短信关联码
            if (BankEnum.SNBANK.name().equals(tryBindCardReq.getBank())) {
                source.setBizCode(tryBindCardResult.getToken()); //openId
                source.setTransSerialNo(tryBindCardResult.getApplyInfoId()); //短信关联码
            }

            //新网银行，存储用户id
            if (BankEnum.XWBANK.name().equals(tryBindCardReq.getBank())) {
                source.setBizCode(tryBindCardResult.getToken()); //资方userId
            }

            CopyObjectUtils.copy(tryBindCardResult.getVLog(), source);
            source.setFund(tryBindCardReq.getBank());
            validationLogMapper.insertSelective(source);
        } else {
            // 绑卡提交阶段全部设置为PROCESS
            queryValidationLog.setStatus(status);
            if (!Strings.isNullOrEmpty(tryBindCardResult.getApplyNo())) {
                queryValidationLog.setTransSerialNo(tryBindCardResult.getApplyNo());
            }
            // 短信验证id更新
            if (StringUtils.isNotBlank(tryBindCardResult.getAuthId())) {
                queryValidationLog.setMessage(tryBindCardResult.getAuthId());
            }
            //京东金条绑卡存储额外信息
            if (BankEnum.JDGOLDBAR.name().equals(tryBindCardReq.getBank())) {
                queryValidationLog.setBizCode(tryBindCardResult.getToken());
                queryValidationLog.setTransSerialNo(tryBindCardReq.getExtParam().get("requestNo").toString());
                queryValidationLog.setThirdPartyChannel(String.valueOf(tryBindCardResult.getApplyInfoId()));
            }
            // 稠州银行绑卡try申请流水号，存储到bizCode
            if (BankEnum.CZBANK.name().equals(tryBindCardReq.getBank())) {
                queryValidationLog.setBizCode(tryBindCardResult.getToken());
            }
            //苏宁银行，存储用户openid和短信关联码
            if (BankEnum.SNBANK.name().equals(tryBindCardReq.getBank())) {
                queryValidationLog.setBizCode(tryBindCardResult.getToken()); //openId
                queryValidationLog.setTransSerialNo(tryBindCardResult.getApplyInfoId()); //短信关联码
            }

            //新网银行，存储用户id
            if (BankEnum.XWBANK.name().equals(tryBindCardReq.getBank())) {
                queryValidationLog.setBizCode(tryBindCardResult.getToken()); //资方userId
            }

            CopyObjectUtils.copy(tryBindCardResult.getVLog(), queryValidationLog);
            validationLogMapper.updateByPrimaryKeySelective(queryValidationLog);
        }
    }

    public ValidationLog querySuccessValidationLog(String uid, String cardNo) {
        ValidationLog validationLog = queryValidationLog(uid, cardNo);
        if (validationLog != null && ValidationLogStatus.SUCCESS.toString().equals(validationLog.getStatus())) {
            return validationLog;
        }
        return null;
    }

    public List<ValidationLog> queryOtherSuccessCard(String uid, String cardNo) {
        ValidationLogExample validationLogExample = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(validationLogExample).andUidEqualTo(uid).andStatusEqualTo(ValidationLogStatus.SUCCESS.toString()).andCardNoNotEqualTo(cardNo);
        return validationLogMapper.selectByExample(validationLogExample);
    }

    public ValidationLog querySuccessValidationLog(LendForm lendForm) {
        ValidationLogExample validationLogExample = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(validationLogExample).andUidEqualTo(lendForm.getUid())
                .andCardNoEqualTo(lendForm.getDebitCardNo())
                .andStatusEqualTo(ValidationLogStatus.SUCCESS.toString());
        List<ValidationLog> validationLogs = validationLogMapper.selectByExample(validationLogExample);
        return CollectionUtils.isEmpty(validationLogs) ? null : validationLogs.get(0);
    }

    public void updateValidationLogStatus(String uid, String cardNo, ValidationLogStatus validationLogStatus) {
        ValidationLogExample validationLogExample = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(validationLogExample).andUidEqualTo(uid).andCardNoEqualTo(cardNo);
        ValidationLog validationLog = new ValidationLog();
        validationLog.setStatus(validationLogStatus.toString());
        validationLogMapper.updateByExampleSelective(validationLog, validationLogExample);
    }

    public ValidationLog getValidationLogByIdNo(String idNo) {
        ValidationLogExample validationLogExample = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(validationLogExample).andCertificateNoEqualTo(idNo);
        List<ValidationLog> validationLogs = validationLogMapper.selectByExample(validationLogExample);
        if (CollectionUtils.isNotEmpty(validationLogs)) {
            return validationLogs.get(0);
        }
        return null;
    }

    public List<ValidationLog> getAllSuccessCardByUid(String uid) {
        ValidationLogExample validationLogExample = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(validationLogExample).andUidEqualTo(uid).andStatusEqualTo(CardBindStatus.SUCCESS.toString());
        return validationLogMapper.selectByExample(validationLogExample);
    }

    /**
     * 清楚默认卡设置
     *
     * @param uid
     */
    public void clearDefaultCardOriginal(String uid) {
        ValidationLogExample validationLogExample = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(validationLogExample).andUidEqualTo(uid);
        ValidationLog validationLog = new ValidationLog();
        validationLog.setStatusOriginal("");
        validationLogMapper.updateByExampleSelective(validationLog, validationLogExample);
    }

    /**
     * 更新默认卡设置
     *
     * @param uid
     * @param cardNo
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateDefaultCardOriginal(String uid, String cardNo) {
        ValidationLogExample validationLogExample = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(validationLogExample).andUidEqualTo(uid).andCardNoEqualTo(cardNo);
        ValidationLog validationLog = new ValidationLog();
        validationLog.setStatusOriginal("DEFAULT");
        validationLogMapper.updateByExampleSelective(validationLog, validationLogExample);
    }

    public void updateValidationLogByUidAndCardNo(ValidationLog validationLog, String uid, String cardNo) {
        ValidationLogExample example = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(example).andUidEqualTo(uid).andCardNoEqualTo(cardNo);
        validationLogMapper.updateByExampleSelective(validationLog, example);
    }

    public void insertSelective(ValidationLog validationLog) {
        validationLogMapper.insertSelective(validationLog);
    }

    public ValidationLog queryValidationLogByOrderNoAndStatus(String stageOrderNo, String status) {
        ValidationLogExample vlExample = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(vlExample).andOrderNoEqualTo(stageOrderNo).andStatusEqualTo(status);
        List<ValidationLog> vLogs = validationLogMapper.selectByExample(vlExample);
        return CollectionUtils.isNotEmpty(vLogs) ? vLogs.get(0) : null;
    }

    /**
     * 同步绑卡成功信息
     *
     * @param tryBindCardReq
     * @param cardId
     */
    public void synBindCardInfo(TryBindCardReq tryBindCardReq, String cardId) {
        ValidationLog queryValidationLog = queryValidationLog(tryBindCardReq.getUid(), tryBindCardReq.getCardNo());
        ValidationLog log = new ValidationLog();
        if (queryValidationLog == null) {
            log.setBankName(tryBindCardReq.getOpenBank());
            log.setCardNo(tryBindCardReq.getCardNo());
            log.setCardType(CardType.DEBIT.toString());
            log.setCertificateNo(tryBindCardReq.getIdNumber());
            //记录绑卡id
            log.setBankInfo(cardId);
            log.setMobile(tryBindCardReq.getUserMobile());
            log.setName(tryBindCardReq.getUserName());
            log.setUid(tryBindCardReq.getUid());
            log.setStatus(StatusEnum.SUCCESS.name());
            validationLogMapper.insertSelective(log);
        } else {
            log.setId(queryValidationLog.getId());
            log.setBankInfo(cardId);
            validationLogMapper.updateByPrimaryKeySelective(log);
        }
    }

    public void updateValidationByExample(ValidationLog validationLog, ValidationLogExample example) {
        initValidationLogExampleCriteria().apply(example);
        validationLogMapper.updateByExampleSelective(validationLog, example);
    }

    public ValidationLog querySuccessCardInfo(String uid, String cardNo) {
        ValidationLogExample validationLogExample = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(validationLogExample).andUidEqualTo(uid).andCardNoEqualTo(cardNo).andStatusEqualTo(ValidationLogStatus.SUCCESS.toString());
        validationLogExample.setOrderByClause("id desc");
        List<ValidationLog> validationLogs = validationLogMapper.selectByExample(validationLogExample);
        return CollectionUtils.isEmpty(validationLogs) ? null : validationLogs.get(0);
    }

    /**
     * 查询该客户该资方下成功的绑卡记录
     *
     * @param uid
     * @param fund
     */
    public List<ValidationLog> queryValidationLogList(String uid, String fund) {
        ValidationLogExample example = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(example).andUidEqualTo(uid).andFundEqualTo(fund).andStatusEqualTo(ValidationLogStatus.SUCCESS.toString());
        List<ValidationLog> validationLogList = validationLogMapper.selectByExample(example);
        return validationLogList;
    }

    public void insertSuccessValidationLog(TryBindCardReq tryBindCardReq) {
        ValidationLog queryValidationLog = queryValidationLog(tryBindCardReq.getUid(), tryBindCardReq.getCardNo());
        ValidationLog log = new ValidationLog();
        if (queryValidationLog != null) {
            log.setId(queryValidationLog.getId());
            log.setMessage("该卡已在资方签约，直接成功！");
            log.setStatus(StatusEnum.SUCCESS.name());
            validationLogMapper.updateByPrimaryKeySelective(log);
            return;
        }
        log.setBankName(tryBindCardReq.getOpenBank());
        log.setCardNo(tryBindCardReq.getCardNo());
        log.setCardType(CardType.DEBIT.toString());
        log.setCertificateNo(tryBindCardReq.getIdNumber());
        log.setStatus(StatusEnum.SUCCESS.name());
        log.setMobile(tryBindCardReq.getUserMobile());
        log.setName(tryBindCardReq.getUserName());
        log.setUid(tryBindCardReq.getUid());
        log.setFund(tryBindCardReq.getBank());
        log.setMessage("该卡已在资方签约，直接成功！");
        validationLogMapper.insertSelective(log);
    }

    public String queryValidationbyBankLog(String uid, String lendCardNo) {
        ValidationLogExample validationLogExample = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(validationLogExample).andCardNoEqualTo(lendCardNo).andUidEqualTo(uid);
        List<ValidationLog> validationLogs = validationLogMapper.selectByExample(validationLogExample);
        return CollectionUtils.isEmpty(validationLogs) ? null : validationLogs.get(0).getThirdPartyChannel();
    }

    public ValidationLog queryValidationbyByUid(String uid, String lendCardNo) {
        ValidationLogExample validationLogExample = new ValidationLogExample();
        initValidationLogExampleCriteria().apply(validationLogExample).andCardNoEqualTo(lendCardNo).andUidEqualTo(uid);
        List<ValidationLog> validationLogs = validationLogMapper.selectByExample(validationLogExample);
        return CollectionUtils.isEmpty(validationLogs) ? null : validationLogs.get(0);
    }

}
