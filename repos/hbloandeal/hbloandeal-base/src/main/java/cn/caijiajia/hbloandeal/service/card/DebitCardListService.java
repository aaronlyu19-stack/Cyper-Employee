package cn.caijiajia.hbloandeal.service.card;

import cn.caijiajia.hbloandeal.service.impl.CardManagerServiceImpl;
import cn.caijiajia.loanproduct.common.Resp.enjoypay.DebitCardListVo;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by Terry on 2019/11/9.
 */
@Service
public class DebitCardListService {
    @Autowired
    private CardManagerServiceImpl cardManagerService;

    public DebitCardListVo getUserCardList(String assetId, String bank, String type, String productType) {
        cn.caijiajia.hbloandeal.common.bo.DebitCardListVo debitCardListVo = cardManagerService.getDebitCardList(assetId, bank, type, productType,null);
        return JSON.toJavaObject((JSON)JSON.toJSON(debitCardListVo), DebitCardListVo.class);
    }
}
