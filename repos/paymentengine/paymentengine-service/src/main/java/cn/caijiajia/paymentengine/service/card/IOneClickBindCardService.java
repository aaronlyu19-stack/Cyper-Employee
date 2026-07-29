package cn.caijiajia.paymentengine.service.card;

import cn.caijiajia.paymentengine.common.request.OneClickBindCardApplyReq;
import cn.caijiajia.paymentengine.common.request.OneClickBindCardBankListReq;
import cn.caijiajia.paymentengine.common.request.OneClickBindCardResultReq;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardApplyResp;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardBankListResp;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardResultResp;

/**
 * @description: 一键绑卡
 * @author: wuqingwu
 * @create: 2021/11/03 14:10
 */
public interface IOneClickBindCardService {

    OneClickBindCardBankListResp getBankList(OneClickBindCardBankListReq oneClickBindCardBankListReq);

    OneClickBindCardApplyResp submitApply(OneClickBindCardApplyReq oneClickBindCardApplyReq);

    OneClickBindCardResultResp queryResult(OneClickBindCardResultReq oneClickBindCardResultReq);
}
