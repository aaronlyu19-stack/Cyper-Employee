package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.SupportCardInfoBo;
import cn.caijiajia.fundcore.bo.common.SupportCardListResultBo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.inter.ISupportBankCard;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * 度小满支持银行卡实现
 *
 * @author liuchenglong
 * @date 2021/09/18 下午3:59
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.DUXIAOMAN)
public class DuxiaomanCardServiceImpl implements ISupportBankCard {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public QuerySupportBankResp querySupportBankResp(QuerySupportBankReq querySupportBankReq) {
        SupportCardListResultBo resultBo = fundGatewayAdaptor.sendMsg(querySupportBankReq.getBankEnum().name(),
                TransCodeEnum.SUPPORT_CARD_QUERY, JSON.toJSONString(querySupportBankReq), SupportCardListResultBo.class);
        log.info("度小满支持银行卡查询网关返回:{}", JSON.toJSONString(resultBo));
        if (Objects.isNull(resultBo) || CollectionUtils.isEmpty(resultBo.getUsableBanks())) {
            return QuerySupportBankResp.builder().supportBanks(new ArrayList<>()).build();
        }
        List<SupportCardInfoBo> usableBanks = resultBo.getUsableBanks();
        Map<String, List<SupportCardInfoBo>> bankCardMap = usableBanks.stream().collect(Collectors.groupingBy(SupportCardInfoBo::getBankName));
        if (!CollectionUtils.isEmpty(usableBanks) && querySupportBankReq.getCardBos() != null) {
            List<QuerySupportBankResp.SupportBank> supportBanks = querySupportBankReq.getCardBos().stream().map(cardBo ->
                    QuerySupportBankResp.SupportBank.builder()
                            .cardNo(cardBo.getCardNo())
                            .cardType(cardBo.getCardType())
                            .bankName(cardBo.getBankName())
                            .isSupport(bankCardMap.containsKey(cardBo.getBankName()) && cardBo.getCardType().equals(CardType.DEBIT)
                                    && checkDebit(bankCardMap.get(cardBo.getBankName())))
                            .build()).collect(toList());
            return QuerySupportBankResp.builder().supportBanks(supportBanks).build();
        }
        if (!CollectionUtils.isEmpty(usableBanks) && "ALL".equals(querySupportBankReq.getReqType())){
            List<QuerySupportBankResp.SupportBank> supportBanks = usableBanks.stream().map(supportCardInfoBo ->
                    QuerySupportBankResp.SupportBank.builder()
                            .bankName(supportCardInfoBo.getBankName())
                            .build()).collect(toList());
            return QuerySupportBankResp.builder().supportBanks(supportBanks).build();
        }
        return QuerySupportBankResp.builder().supportBanks(new ArrayList<>()).build();
    }

    private boolean checkDebit(List<SupportCardInfoBo> cardInfoBos) {
        List<SupportCardInfoBo> list = cardInfoBos.stream().filter(v -> Objects.equals("1", v.getBankType())).collect(Collectors.toList());
        return !CollectionUtils.isEmpty(list);
    }
}
