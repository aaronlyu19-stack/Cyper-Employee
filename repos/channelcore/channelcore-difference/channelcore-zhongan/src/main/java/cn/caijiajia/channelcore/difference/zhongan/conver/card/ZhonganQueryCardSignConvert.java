package cn.caijiajia.channelcore.difference.zhongan.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.conver.ZhonganGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.card.ZhonganQueryCardSignRequest;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.card.ZhonganQueryCardSignResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@HttpHandlerConvertor(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "queryCardSign")
public class ZhonganQueryCardSignConvert extends ZhonganGroovyHttpConvertor {

    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        ZhonganQueryCardSignRequest zhonganQueryCardSignRequest = JSONObject.parseObject(obj.toString(), ZhonganQueryCardSignRequest.class);
        ValidateUtil.validate(zhonganQueryCardSignRequest);

        QueryCardRequest qcr = new QueryCardRequest();
        qcr.setUserId(zhonganQueryCardSignRequest.getThirdUserNo());
        qcr.setBankCardType(CardType.DEBIT.name());
        // cardNo 不为空，返回匹配的卡数据
        HttpReqContextLocal.getArgs().put("cardNo", zhonganQueryCardSignRequest.getCardNo());
        HttpReqContextLocal.getArgs().put("loanOuterNo", zhonganQueryCardSignRequest.getLoanOuterNo());

        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryCardResponse queryCardResponse = (QueryCardResponse) obj;
        List<QueryCardResponse.CardResponse> cards = queryCardResponse.getBankCardList();
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        ZhonganQueryCardSignResponse cardSignResponse = new ZhonganQueryCardSignResponse();
        zhonganResponseBody.setResult(cardSignResponse);
        //根据最后一次试算资方判断卡片是否和资方签约
        LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(queryCardResponse.getUserId(), HttpReqContextLocal.getChannel());
        String cardNo = (String) HttpReqContextLocal.getArgs().get("cardNo");
        List<QueryCardResponse.CardResponse> signCards = new ArrayList<>();
        if (lendTrailLog != null) {
            signCards = cards.stream().filter(cardResponse -> {
                return (StringUtils.isNotBlank(lendTrailLog.getBank()) && lendTrailLog.getBank().equals(cardResponse.getAssetBank()) && cardResponse.getSignStatus() == 1 && cardNo.equals(cardResponse.getCardNo()));
            }).collect(Collectors.toList());
        }

        cardSignResponse.setStatus("2");
        String loanOuterNo= (String) HttpReqContextLocal.getArgs().get("loanOuterNo");
        String lendOrderAssetBank=null;
        if(StringUtils.isNotEmpty(loanOuterNo)){
            LendOrderExt lendOrderExt=lendOrderExtWrapMapper.queryExtBySerialAndChannel(loanOuterNo,ZhonganSystemConstant.RouteName_Code);
            lendOrderAssetBank=lendOrderExt.getBank();
        }
        for (QueryCardResponse.CardResponse card : cards) {
            if (StringUtils.equals(cardNo, card.getCardNo())) {
                cardSignResponse.setBankCode(card.getBankNo());
                cardSignResponse.setBankName(card.getBankName());
                cardSignResponse.setCardNo(card.getCardNo());
                cardSignResponse.setIsRelationCard(card.getIsDefaultCard() == 1 ? "1" : "2");
                if(StringUtils.isNotEmpty(lendOrderAssetBank)){
                    if(StringUtils.equals(lendOrderAssetBank, card.getAssetBank())){
                        //还款场景
                        cardSignResponse.setStatus("1");
                    }
                }else if (signCards.size() > 0) {
                    //借款场景
                    cardSignResponse.setStatus("1");
                }
            }
        }

        return zhonganResponseBody;
    }


}
