package cn.caijiajia.repayengineapi.api;

import cn.caijiajia.repayengine.common.api.req.CreateCardReq;
import cn.caijiajia.repayengine.common.api.resp.CreateCardResp;
import cn.caijiajia.repayengineapi.integration.CustomercenterClientService;
import cn.caijiajia.repayengineapi.integration.bo.CreateCardBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 卡信息
 * @description: 卡信息
 * @author: wuqingwu
 * @create: 2024/09/25 16:50
 */
@Service
public class CardInfoApiService {


    @Autowired
    private CustomercenterClientService customercenterClientService;


    /**
     * 场景卡信息
     * @param req 请求对象
     * @return 卡id
     */
    public CreateCardResp createCard(CreateCardReq req) {
        String cardId = customercenterClientService.createCard(CreateCardBo.builder()
                .bindChannel(req.getCardChannel())
                .cardNo(req.getCardNo())
                .cardType(req.getCardType())
                .certificateNo(req.getCertificateNo())
                .certificateType(req.getCertificateType())
                .creditLimit(req.getCreditLimit())
                .mobile(req.getBankMobile())
                .name(req.getUserName())
                .repaymentDay(req.getRepaymentDay())
                .scene(req.getSceneCode())
                .uid(req.getUid())
                .build());
        return CreateCardResp.builder().cardId(cardId).build();
    }
}
