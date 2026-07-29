package cn.caijiajia.paymentengine.service.card;

import cn.caijiajia.paymentengine.common.request.ContractChannelReq;
import cn.caijiajia.paymentengine.common.response.ContractChannelResp;

/**
 * 卡管理
 * @description: 卡管理
 * @author: wuqingwu
 * @create: 2024/10/12 10:47
 */
public interface ICardManageService {
    /**
     * 卡签约渠道查询
     * @param contractChannelReq 请求信息
     * @return 签约渠道
     */
    ContractChannelResp queryContractChannel(ContractChannelReq contractChannelReq);
}
