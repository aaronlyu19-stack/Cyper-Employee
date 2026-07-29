package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bankgateway.common.dto.ValidationLogDto;
import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.callback.BindCardNotifyResult;
import cn.caijiajia.fundcore.constant.mq.RabbitProducerConstants;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.domain.ValidationLogExample;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.org.apache.commons.lang3.StringUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
@SupportBizEnum(supportBiz = BizSupportEnum.VERIFY_CARD_NOTIFY)
public class VerifyCardNotifyHandler extends DefaultFundgwCallbackHandler<BindCardNotifyResult> {

    @Autowired
    protected TransLogService transLogService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private ValidationLogService validationLogService;
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    @Autowired
    private VerifyCardNotifyHandler verifyCardNotifyHandler;

    private static List statusList = Lists.newArrayList(StatusEnum.SUCCESS.toString(),StatusEnum.FAIL.toString());

    @Override
    protected String getBizSerial(FundGwCallbackEvent event, BindCardNotifyResult result) {

        log.info("VerifyCardNotifyHandler,{}",JSONObject.toJSONString(result));

        String bizSerial = result.getTransSerialNo();
        if (StringUtils.isNotBlank(bizSerial)) {
            CreditInfo creditInfo =creditInfoService.getCreditInfoByRsv1(result.getCreditNo());
            ValidationLogExample validationLogExample =new ValidationLogExample();
            validationLogExample.createCriteria().andUidEqualTo(creditInfo!=null?creditInfo.getUid():null)
                    .andTransSerialNoEqualTo(bizSerial)
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            ValidationLog validationLog = validationLogService.queryValidationLogByExample(validationLogExample);
            if (validationLog != null && statusList.contains(result.getStatus().toString())) {
                ValidationLog vLog = new ValidationLog();
                vLog.setStatus(result.getStatus().toString());
                validationLogService.updateValidationLogByUidAndCardNo(vLog,validationLog.getUid(),validationLog.getCardNo());
                // 如果绑卡成功，清除老的默认卡，设置当期卡为默认卡
                if (ValidationLogStatus.SUCCESS.toString().equals(vLog.getStatus())) {
                    verifyCardNotifyHandler.updateCardOriginalStatus(validationLog.getUid(), validationLog.getCardNo());
                }
                // 发消息
                ValidationLogDto validationLogDto = ValidationLogDto.builder().bank(validationLog.getFund()).transSerialNo(validationLog.getTransSerialNo())
                        .cardNo(validationLog.getCardNo()).status(result.getStatus().toString()).message(result.getRetMsg())
                        .uid(validationLog.getUid()).build();
                sendMqMessage(validationLogDto);
            }else{
                log.warn("VerifyCardNotifyHandler-绑卡结果回调异常,{}",JSONObject.toJSONString(result));
            }
        }
        return null;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateCardOriginalStatus(String uid, String cardNo) {
        validationLogService.clearDefaultCardOriginal(uid);
        validationLogService.updateDefaultCardOriginal(uid, cardNo);
    }
    /**
     * 发消息
     * @param validationLog
     */
    public void sendMqMessage(ValidationLogDto validationLog){
        rabbitTemplate.convertAndSend(RabbitProducerConstants.EXCHANGE_FUNDCORE_VERIFY_CARD_MSG, null, validationLog);

    }
    @Override
    public JSONObject buildBody(BindCardNotifyResult result) {
        return null;
    }
}
