package cn.caijiajia.hbloandeal.service.card;


import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.hbloandeal.bo.card.CardAsyConfig;
import cn.caijiajia.hbloandeal.bo.card.CardResultBaseBo;
import cn.caijiajia.hbloandeal.card.req.resp.VerifyVCodeResp;
import cn.caijiajia.hbloandeal.common.bo.HbDebitCard;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.response.ConfirmBindCardResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Created by chencheng on 2018/1/31.
 * 卡管理操作服务类
 */
@Slf4j
@Service
public class CardManageService {

    @Autowired
    private QuerySupportCardList querySupportCardList;

    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    /**
     * 处理异常
     *
     * @param e
     * @param resultBo
     * @throws Exception
     */
    public void doException(Exception e, CardResultBaseBo resultBo) throws Exception {
        if (e == null) {
            return;
        }

        if (!(e instanceof CjjException)) {
            throw e;
        }

        Integer level = e instanceof CjjClientException ? 0 : 1;
        resultBo.setErrorLevel(level);
        resultBo.setE(e);
        resultBo.setCode(((CjjException) e).getCode());
        resultBo.setMessage(e.getMessage());
        resultBo.setStatus(CardBindStatusEnum.FAILED);
    }

    /**
     * 不支持的银行卡置灰
     *
     * @param debitCardList 储蓄卡列表
     */
    public void filterUnSupportCard(List<HbDebitCard> debitCardList) {
        debitCardList.forEach(hbDebitCard -> {
            if (hbDebitCard.isAvailable() && !isSupportCard(hbDebitCard.getBankName())) {
                hbDebitCard.setAvailable(false);
                hbDebitCard.setMsg(configs.getUserCardListConfig().getUnSupportDebitCardMsg());
            }
        });
    }

    /**
     * 通过payment判断当前银行卡是否支持
     *
     * @param bankName
     * @return
     */
    public boolean isSupportCard(String bankName) {
        List<String> supportCardList = querySupportCardList.get(new QuerySupportCardList.Req());
        if (CollectionUtils.isNotEmpty(supportCardList)) {
            return supportCardList.contains(bankName);
        }
        return true;
    }

    /**
     * 动码校验-是否属于异步绑卡
     *
     * @param loanLifeToken
     * @param resp
     */
    public VerifyVCodeResp asynchronousCardBind(String loanLifeToken, ConfirmBindCardResp resp) {
        try {
            if (null == resp){
                return null;
            }
            //非处理中返回
            if (!TransStatus.PROCESSING.name().equals(resp.getTransStatus())){
                return null;
            }
            //获取需要异步绑卡的资方集合
            CardAsyConfig cardAsyConfig = configs.getAsyCardBankInfo();
            if (null == cardAsyConfig){
                return null;
            }
            if (StringUtil.isNullOrEmpty(loanLifeToken)){
                return null;
            }
            String bank = lendV2CacheService.getAssetBank(loanLifeToken);
            if (StringUtil.isNullOrEmpty(bank)){
                return null;
            }
            List<String> bankList = cardAsyConfig.getAsyCardBankList();
            if (CollectionUtils.isEmpty(bankList)){
                return null;
            }
            if (bankList.contains(bank)){

                Map<String,CardAsyConfig.CardAsyInfo> asyCardBankInfo = cardAsyConfig.getAsyCardBankInfo();
                CardAsyConfig.CardAsyInfo cardAsyInfo = asyCardBankInfo.get(bank);

                return VerifyVCodeResp.builder()
                        .needQueryResult(true)
                        .pollingInterval(cardAsyInfo.getPollingInterval())
                        .pollingTimeOut(cardAsyInfo.getPollingTimeOut())
                        .transSerial(resp.getTransSerial())
                        .title(cardAsyInfo.getTitle())
                        .subTitle(cardAsyInfo.getSubTitle())
                        .build();
            }
            return VerifyVCodeResp.builder().needQueryResult(false).build();
        }catch (Exception e){
            log.info("动码校验-是否属于异步绑卡异常",e);
        }
        return null;
    }
}
