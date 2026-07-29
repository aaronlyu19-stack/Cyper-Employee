package cn.caijiajia.repayfront.service;

import cn.caijiajia.repayfront.common.req.RepayRuleConfReq;
import cn.caijiajia.repayfront.common.req.SettleShowCheckReq;
import cn.caijiajia.repayfront.common.resp.RepayRuleConfResp;
import cn.caijiajia.repayfront.common.resp.SettleShowCheckResp;


/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/09/19 11:34
 */
public interface IRepayRuleService {
    RepayRuleConfResp repayRuleConfig(RepayRuleConfReq repayRuleConfReq);

    SettleShowCheckResp settleShowCheck(SettleShowCheckReq settleShowCheckReq);
}
