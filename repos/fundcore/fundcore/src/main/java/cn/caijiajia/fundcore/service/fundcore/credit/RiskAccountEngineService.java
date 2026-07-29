package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.accountbalance.common.constant.AccountStatusEnum;
import cn.caijiajia.bankgateway.common.msg.CreditChangeMsg;
import cn.caijiajia.fundcore.aspect.retry.RetrySign;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.constant.mq.RabbitProducerConstants;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.text.ParseException;
import java.util.Date;
import java.util.Optional;

/**
 * @author MJC
 * @create 2021/8/18
 * @desc 调用 riskAccountEngine 服务
 **/
@Slf4j
@Component
public class RiskAccountEngineService {

    @Autowired
    private CreditInfoService creditInfoService;

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    /**
     * 调用riskAccountEngine 授信信息变更
     *
     * @param notifyCreditChangeDto
     */
    @RetrySign
    public void notifyCreditChange(NotifyCreditChangeDto notifyCreditChangeDto) {
        sendCreditChangeMq(notifyCreditChangeDto);
    }

    /**
     * 转换为riskAccountEngine 账户状态
     * 1. 授信状态成功
     * 1.1 账户状态正常 或者 为空
     * 结果：有效
     * 2. 授信状态拒绝
     * 结果：拒绝
     *
     * @param notifyCreditChangeDto
     * @return
     */
    public AccountStatusEnum convertAccountStatus(NotifyCreditChangeDto notifyCreditChangeDto) {
        if (CreditInfoService.CREDIT_SUCCESS_STATUS.contains(notifyCreditChangeDto.getCreditStatus())) {
            if (notifyCreditChangeDto.getAccountStatus() == null || cn.caijiajia.fundcore.enums.AccountStatusEnum.NORMAL.equals(notifyCreditChangeDto.getAccountStatus())) {
                return AccountStatusEnum.ACTIVE;
            }
        }
        return AccountStatusEnum.INACTIVE;
    }

    public AccountStatusEnum convertAccountStatus(String creditStatus, String accountStatus) {
        if (CreditInfoService.CREDIT_SUCCESS_STATUS.contains(creditStatus)) {
            if (StringUtils.isEmpty(accountStatus) || cn.caijiajia.fundcore.enums.AccountStatusEnum.NORMAL.getCode().equals(accountStatus)) {
                return AccountStatusEnum.ACTIVE;
            }
        }
        return AccountStatusEnum.INACTIVE;
    }

    public void sendCreditChangeMq(NotifyCreditChangeDto notifyCreditChangeDto) {
        try {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(notifyCreditChangeDto.getUid()).bank(notifyCreditChangeDto.getBank())
                    .assetId(notifyCreditChangeDto.getAssetId()).build());
            if (Optional.ofNullable(creditInfo.getCreditAvailableLimit()).orElse(0) > Optional.ofNullable(creditInfo.getCreditLimit()).orElse(0)) {
                throw new RuntimeException("可用额度大于授信额度");
            }
            CreditChangeMsg creditChangeMsg = new CreditChangeMsg();
            creditChangeMsg.setBank(creditInfo.getChannel());
            creditChangeMsg.setAssetId(creditInfo.getChannel());
            creditChangeMsg.setBizSerial(notifyCreditChangeDto.getBizSerial());
            creditChangeMsg.setUid(creditInfo.getUid());
            creditChangeMsg.setAccountStatus(convertAccountStatus(creditInfo.getCreditStatus(), creditInfo.getAccountStatus()));
            creditChangeMsg.setLimit(creditInfo.getCreditLimit());
            creditChangeMsg.setExpireDate(StringUtils.isNotBlank(creditInfo.getRsv2()) ? DateUtils.stringToDate(creditInfo.getRsv2().replace("-",""), DateStyle.YYYYMMDD) : notifyCreditChangeDto.getExpireDate());
            creditChangeMsg.setAvailableLimit(creditInfo.getCreditAvailableLimit());
            creditChangeMsg.setFundInterestRate(creditInfo.getFundInterestRate());
            creditChangeMsg.setAccountActivityStatus(convertAccountStatus(creditInfo));
            creditChangeMsg.setFundAccountStatus(creditInfo.getAccountStatus());
            creditChangeMsg.setCreditStatus(creditInfo.getCreditStatus());
            // 临时额度信息
//            creditChangeMsg.setTempLimit(creditInfo.getTemporaryTotalLimit());
//            creditChangeMsg.setTempCreditLimit(creditInfo.getTemporaryAvailableLimit());
//            creditChangeMsg.setTempLimitEndDate(creditInfo.getTemporaryDueDate());

            rabbitTemplate.convertAndSend(RabbitProducerConstants.EXCHANGE_FUNDCORE_CREDIT_CHANGE_MSG, null, creditChangeMsg);
        } catch (Exception e) {
            log.warn("Failed to send credit change msg into queue: " + JSON.toJSONString(notifyCreditChangeDto), e);
        }
    }

    private String convertAccountStatus(CreditInfo creditInfo) {
        return Optional.ofNullable(creditInfo)
                .filter(info -> info.getCreditStatus() != null && CreditStatusEnum.SUCCESS.toString().equals(info.getCreditStatus()))
                .filter(info -> info.getAccountStatus() != null && cn.caijiajia.fundcore.enums.AccountStatusEnum.NORMAL.getCode().equals(info.getAccountStatus()))
                .filter(info -> info.getRsv2() != null && DateUtils.compareDate(DateUtils.stringToDate(info.getRsv2(), DateStyle.YYYY_MM_DD.getValue()), new Date()) >= 0)
                .map(info -> "ACTIVE")
                .orElse("INACTIVE");
    }
}
