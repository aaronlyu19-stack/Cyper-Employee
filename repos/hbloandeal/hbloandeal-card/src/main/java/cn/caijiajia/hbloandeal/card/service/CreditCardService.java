package cn.caijiajia.hbloandeal.card.service;

import cn.caijiajia.cardengine.common.req.BindCreditCardReq;
import cn.caijiajia.cardengine.feign.CreditCardFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.UserApplyInfo;
import cn.caijiajia.hbloandeal.card.bo.CreditBindReq;
import cn.caijiajia.hbloandeal.card.config.CreditConfig;
import cn.caijiajia.hbloandeal.card.req.CardV2BindReq;
import cn.caijiajia.hbloandeal.card.vo.SupportBankBindVo;
import cn.caijiajia.hbloandeal.common.constants.CardOperateConstants;
import cn.caijiajia.hbloandeal.delegator.UserApplyInfoDelegator;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.paymentengine.common.request.CreditBindCardReq;
import cn.caijiajia.paymentengine.feignclient.BindCreditCardFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 功能描述：信用卡相关功能
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/10/27 3:34 下午
 */


@Slf4j
@Service
public class CreditCardService {

    @Resource
    private CreditConfig creditConfig;

    @Resource
    private CardSupportService cardSupportService;

    @Autowired
    private UserApplyInfoDelegator userApplyInfoDelegator;

    @Autowired
    private CreditCardFeignClient creditCardFeignClient;

    @Autowired
    private BurialPointRecordService burialPointRecordService;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private BindCreditCardFeignClient bindCreditCardFeignClient;


    /**
     * 绑定信用卡卡页配置信息
     *
     * @return 绑定信用卡信息
     */
    public SupportBankBindVo getBindCreditInfoConf() {
        return creditConfig.getSupportCreditBankBindInfo();
    }


    /**
     * 绑定信用卡
     *
     * @param creditBindReq 信用卡绑定请求
     */
    public void bindCreditCard(CreditBindReq creditBindReq) {
        CardV2BindReq cardV2BindReq = new CardV2BindReq();
        BeanUtils.copyProperties(creditBindReq, cardV2BindReq);
        bindCreditCardSupport(cardV2BindReq);
    }

    /**
     * 绑定信用卡
     *
     * @param bindCardReq 绑卡请求参数
     */
    public void bindCreditCardSupport(CardV2BindReq bindCardReq) {
        //设置用户信息
        UserApplyInfo userInfoResp = userApplyInfoDelegator.getUserApplyInfo(ParameterThreadLocal.getUid());
        BindCreditCardReq req = BindCreditCardReq.builder()
                .uid(userInfoResp.getUid())
                .cardNo(bindCardReq.getCardNo())
                .idNo(userInfoResp.getIdentificationNo())
                .name(bindCardReq.getName())
                .repayDay(String.valueOf(bindCardReq.getRepayDay()))
                .build();
        try {
            if (switchConfigService.cardenegineOfflineSwitch()) {
                bindCreditCardFeignClient.bindCard(CreditBindCardReq.builder()
                        .uid(userInfoResp.getUid())
                        .cardNo(bindCardReq.getCardNo())
                        .certificateNo(userInfoResp.getIdentificationNo())
                        .userName(bindCardReq.getName())
                        .repayDay(String.valueOf(bindCardReq.getRepayDay()))
                        .build());
            } else {
                creditCardFeignClient.bindCard(req);
            }

            burialPointRecordService.preBindDebitCardResp(bindCardReq);
        } catch (HttpClientException e) {
            log.warn("信用卡绑卡失败了", e);
            throw new CjjClientException(CardOperateConstants.CARD_VALID_ERROR_CODE, e.getMessage());
        } catch (Exception e) {
            log.warn("信用卡绑卡失败", e);
            String errorMessage = null;
            if (e instanceof CjjClientException) {
                errorMessage = e.getMessage();
            }
            if (StringUtils.isNotEmpty(errorMessage)) {
                throw new CjjClientException(CardOperateConstants.CARD_VALID_ERROR_CODE, errorMessage);
            } else {
                throw new CjjClientException(CardOperateConstants.CARD_VALID_ERROR_CODE, cardSupportService.getBindCardErrorMsgByCode(CardOperateConstants.CARD_VALID_ERROR_CODE.toString()), CjjException.ErrorLevel.NORMAL);
            }
        }
    }
}
