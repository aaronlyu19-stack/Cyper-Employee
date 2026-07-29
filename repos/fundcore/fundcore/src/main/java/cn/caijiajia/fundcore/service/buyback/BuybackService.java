package cn.caijiajia.fundcore.service.buyback;

import cn.caijiajia.fundcore.bo.common.BuybackResult;
import cn.caijiajia.fundcore.bo.fundcorebo.BuybackBo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BuybackService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;


    public BuybackResult buybackApply(BuybackBo buybackBo) {

        return fundGatewayAdaptor.sendMsg(buybackBo.getBank(), TransCodeEnum.BUYBACK_APPLY, JSON.toJSONString(buybackBo), BuybackResult.class);
    }

    public BuybackResult buybackQuery(BuybackBo buybackBo) {
        return fundGatewayAdaptor.sendMsg(buybackBo.getBank(), TransCodeEnum.BUYBACK_QUERY, JSON.toJSONString(buybackBo), BuybackResult.class);
    }














}
