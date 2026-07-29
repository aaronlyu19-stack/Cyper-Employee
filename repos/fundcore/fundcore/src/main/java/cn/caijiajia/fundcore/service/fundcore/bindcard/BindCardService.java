package cn.caijiajia.fundcore.service.fundcore.bindcard;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardResp;
import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bankgateway.common.bo.TryBindCardResp;
import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundcore.bo.common.ConfirmBindCardResult;
import cn.caijiajia.fundcore.bo.common.TryBindCardResult;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.BindCardErrorEnum;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.monitor.LogMonitorEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.util.LogMonitorUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class BindCardService {

    private static final String MOBILE_ERROR_MSG = "银行卡预留手机号有误";

    @Autowired
    private ValidationLogService validationLogService;
    @Resource
    private Configs configs;
    //添加交易表处理service,记录绑卡失败的记录
    @Autowired
    private TransLogService transLogService;

    @Autowired
    private CommonConfigs commonConfigs;


    /**
     * 是否已绑卡
     *
     * @param tryBindCardReq
     * @return
     */
    public Boolean alreadyBindCard(TryBindCardReq tryBindCardReq) {
        Boolean isBindCard = false;
        ValidationLog validationLog = validationLogService.queryValidationLog(tryBindCardReq.getUid(), tryBindCardReq.getCardNo());
        if (validationLog != null && ValidationLogStatus.SUCCESS.toString().equals(validationLog.getStatus())) {
            isBindCard = true;
        }
        return isBindCard;
    }


    public Boolean alreadyBindCard(ConfirmBindCardReq confirmBindCardReq) {
        Boolean isBindCard = false;
        ValidationLog validationLog = validationLogService.queryValidationLog(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
        if (validationLog != null && ValidationLogStatus.SUCCESS.toString().equals(validationLog.getStatus())) {
            isBindCard = true;
        }
        return isBindCard;
    }

    /**
     * build 绑卡申请同步返回
     *
     * @param bizSerial
     * @param tryBindCardReq
     * @param tryBindCardResult
     * @return
     */
    public TryBindCardResp buildTryBindCardResp(String bizSerial, TryBindCardReq tryBindCardReq, TryBindCardResult tryBindCardResult) {
        if (tryBindCardResult != null && StatusEnum.SUCCESS.equals(tryBindCardResult.getStatus())) {
            if (CollectionUtils.isNotEmpty(configs.getPreLendBindCardCheck())
                    && configs.getPreLendBindCardCheck().contains(tryBindCardReq.getBank())
                    && BooleanUtils.isFalse(tryBindCardResult.getFundSend())) {
                //标准文档对接的轻资产用户，如果已经绑过卡片了，则直接return不再走绑卡确认接口
                return buildBindCardSuccessResp(Boolean.FALSE);
            }
            validationLogService.insertOrUpdateValidationLog(tryBindCardReq, tryBindCardResult);
            boolean isFundSend = Optional.ofNullable(tryBindCardResult.getFundSend()).orElse(true);
            return buildBindCardSuccessResp(isFundSend);
        }

        if (tryBindCardResult != null && StringUtils.isNotBlank(tryBindCardResult.getRetMsg()) && MOBILE_ERROR_MSG.equals(tryBindCardResult.getRetMsg())) {
            //添加绑卡申请失败新增trans_log记录逻辑
            TransLog transLog = packageTransLog(bizSerial, tryBindCardReq, tryBindCardResult);
            transLogService.insertTransLog(transLog);
            return buildBindCardFailResp(BindCardErrorEnum.MOBILE_ERROR, MOBILE_ERROR_MSG);
        }
        //添加绑卡申请失败新增trans_log记录逻辑
        TransLog transLog = packageTransLog(bizSerial, tryBindCardReq, tryBindCardResult);
        transLogService.insertTransLog(transLog);
        return buildBindCardFailResp(BindCardErrorEnum.CARD_INVALID, transLog.getMessage());
    }

    /**
     * 封装trans_log
     *
     * @param bizSerial
     * @param tryBindCardReq
     * @param tryBindCardResult
     * @return
     */
    private TransLog packageTransLog(String bizSerial, TryBindCardReq tryBindCardReq, TryBindCardResult tryBindCardResult) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        if (tryBindCardResult != null && !Strings.isNullOrEmpty(tryBindCardResult.getApplyNo())) {
            transLog.setSerialNo(tryBindCardResult.getApplyNo());
        }
        transLog.setBizSerial(bizSerial);
        transLog.setCardNo(tryBindCardReq.getCardNo());
        transLog.setCardType(CardType.DEBIT.toString());
        transLog.setCertificateNo(tryBindCardReq.getIdNumber());
        transLog.setName(tryBindCardReq.getUserName());
        transLog.setUid(tryBindCardReq.getUid());
        transLog.setTransType(BizSupportEnum.TRY_BIND_CARD.toString());
        transLog.setSubTransType(tryBindCardReq.getBank() + "_" + BizSupportEnum.TRY_BIND_CARD.toString());
        transLog.setBank(tryBindCardReq.getBank());
        transLog.setMerchDate(new Date());
        transLog.setResult(TransResultStatus.FAILED.toString());
        if (tryBindCardResult == null) {
            transLog.setMessage("绑卡申请失败，资方网络异常");
            transLog.setRespInfo("绑卡申请失败，资方网络异常");
        } else {
            transLog.setRespCode(tryBindCardResult.getRetCode());
            String retMsg = tryBindCardResult.getRetMsg();
            transLog.setMessage(StringUtils.isBlank(retMsg) ? "" : (retMsg.length() > 45 ? retMsg.substring(0, 44) : retMsg));
            transLog.setRespInfo(tryBindCardResult.toString());
        }
        return transLog;

    }

    /**
     * 封装trans_log
     * *
     *
     * @param bizSerial
     * @param vLog
     * @param result
     * @return
     */
    private TransLog packageTransLogConfirm(String bizSerial, ValidationLog vLog, ConfirmBindCardResult result) {
        TransLog transLog = new TransLog();
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        transLog.setTransSerial(UUID.randomUUID().toString());
        if (!Strings.isNullOrEmpty(vLog.getTransSerialNo())) {
            transLog.setSerialNo(vLog.getTransSerialNo());
        }
        transLog.setBizSerial(bizSerial);
        transLog.setCardNo(vLog.getCardNo());
        transLog.setCardType(vLog.getCardType());
        transLog.setCertificateNo(vLog.getCertificateNo());
        transLog.setName(vLog.getName());
        transLog.setUid(vLog.getUid());
        transLog.setTransType(BizSupportEnum.CONFIRM_BIND_CARD.toString());
        transLog.setSubTransType(bank + "_" + BizSupportEnum.CONFIRM_BIND_CARD.toString());
        transLog.setBank(bank);
        transLog.setMerchDate(new Date());
        transLog.setResult(TransResultStatus.FAILED.toString());
        if (result == null) {
            transLog.setMessage("绑卡申请确认失败，资方网络异常");
            transLog.setRespInfo("绑卡申请确认失败，资方网络异常");
        } else {
            transLog.setRespCode(result.getRetCode());
            transLog.setMessage(StringUtils.isBlank(result.getRetMsg()) ? "" : result.getRetMsg());
            transLog.setRespInfo(result.toString());
        }
        return transLog;
    }

    /**
     * build绑卡申请成功返回
     *
     * @param isFundSend
     * @return
     */
    public TryBindCardResp buildBindCardSuccessResp(Boolean isFundSend) {
        return TryBindCardResp.builder()
                .status(TransResultStatus.SUCCESS.toString())
                .sendVcode(isFundSend)
                .build();
    }

    /**
     * build绑卡申请失败返回
     *
     * @param bindCardErrorEnum
     * @param errMsg
     * @return
     */
    public TryBindCardResp buildBindCardFailResp(BindCardErrorEnum bindCardErrorEnum, String errMsg) {

        // 增加日志监控
        LogMonitorUtil.monitor(LogMonitorEnum.BIND_CARD_FAIL, DbKeyThreadlocalStore.getBankThreadLocal(), bindCardErrorEnum.name());

        return TryBindCardResp.builder()
                .status(TransResultStatus.FAILED.toString())
                .sendVcode(true)
                .code(bindCardErrorEnum.toString())
                .message(errMsg)
                .build();
    }

    /**
     * build 绑卡提交返回
     *
     * @param bizSerial
     * @param result
     * @param vLog
     * @return
     */
    public ConfirmBindCardResp buildConfirmBindCardResp(String bizSerial, ConfirmBindCardResult result, ValidationLog vLog) {
        if (result != null && StatusEnum.SUCCESS.equals(result.getStatus())) {
            if (!commonConfigs.getConfirmCardNotFillMsgBanks().contains(DbKeyThreadlocalStore.getBankThreadLocal())) {
                vLog.setMessage(result.getRetMsg());
            }
            validationLogService.updateValidationLogStatusSuccess(vLog, result);
            return buildConfirmBindCardResp(result, vLog);
        }
        //添加绑卡确认失败新增trans_log记录逻辑
        TransLog transLog = packageTransLogConfirm(bizSerial, vLog, result);
        transLogService.insertTransLog(transLog);
        return buildConfirmBindCardFailedResp(BindCardErrorEnum.V_CODE_ERROR, transLog.getMessage(), vLog);
    }

    /**
     * 等待绑卡结果回调
     *
     * @param result
     * @param vLog
     * @return
     */
    public ConfirmBindCardResp buildConfirmBindCardResp(ConfirmBindCardResult result, ValidationLog vLog) {
        return ConfirmBindCardResp.builder()
                .code(result.getRetCode())
                .message(result.getRetMsg())
                .transSerialNo(vLog.getTransSerialNo())
                .result(result.getStatus().toString())
                .build();
    }

    /**
     * build绑卡提交
     * 成功返回
     *
     * @return
     */
    public ConfirmBindCardResp buildConfirmBindCardSuccessResp() {
        return ConfirmBindCardResp.builder().result(TransResultStatus.SUCCESS.toString()).build();
    }

    /**
     * 确认绑卡失败
     *
     * @param bindCardErrorEnum
     * @param errMsg
     * @param vLog
     * @return
     */
    public ConfirmBindCardResp buildConfirmBindCardFailedResp(BindCardErrorEnum bindCardErrorEnum, String errMsg, ValidationLog vLog) {
        return ConfirmBindCardResp.builder()
                .code(bindCardErrorEnum.toString())
                .transSerialNo(vLog.getTransSerialNo())
                .message(errMsg)
                .result(TransResultStatus.FAILED.toString())
                .build();
    }

    /**
     * build绑卡提交
     * 失败返回
     *
     * @param bindCardErrorEnum
     * @param errMsg
     * @return
     */
    public ConfirmBindCardResp buildConfirmBindCardFailResp(BindCardErrorEnum bindCardErrorEnum, String errMsg) {
        return ConfirmBindCardResp.builder()
                .code(bindCardErrorEnum.toString())
                .message(errMsg)
                .result(TransResultStatus.FAILED.toString())
                .build();
    }

    /**
     * build 是否发送验证码
     *
     * @param tryBindCardResult
     * @return
     */
    public TryBindCardResp buildRepayNeedSendSms(TryBindCardResult tryBindCardResult) {
        if (tryBindCardResult != null && StatusEnum.SUCCESS.equals(tryBindCardResult.getStatus())) {
            boolean isFundSend = Optional.ofNullable(tryBindCardResult.getFundSend()).orElse(false);
            return buildBindCardSuccessResp(isFundSend);
        }

        if (tryBindCardResult != null && StringUtils.isNotBlank(tryBindCardResult.getRetMsg()) && MOBILE_ERROR_MSG.equals(tryBindCardResult.getRetMsg())) {
            return buildBindCardFailResp(BindCardErrorEnum.MOBILE_ERROR, MOBILE_ERROR_MSG);
        }
        return buildBindCardFailResp(BindCardErrorEnum.CARD_INVALID, "提交绑卡申请失败");
    }
}
