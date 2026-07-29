package cn.caijiajia.repayfront.service;

import cn.caijiajia.repayfront.common.req.*;
import cn.caijiajia.repayfront.common.resp.*;
import cn.caijiajia.repayfront.common.vo.RefusedRepayPlanVo;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;

import java.util.List;

/**
 * Created by zengxiaojie on 2019/7/2.
 */
public interface IRepayOrderService {

    /**
     * 资金配置中心还款公共规则检查
     *
     * @param repayOrderBoList
     * @return
     */
    List<RefusedRepayPlanVo> commonRepayCheck(List<RepayOrderBo> repayOrderBoList);

    /**
     * 还款规则置灰（包含线上、线下的所有还款规则校验功能）
     *
     * @param repayOrderGrayReq
     * @return
     */
    RepayOrderGrayResp repayGray(RepayOrderGrayReq repayOrderGrayReq);

    /**
     * 还款规则置灰（包含线上、线下的所有还款规则校验功能）
     * 按模式聚合结果
     *
     * @param repayOrderModeGrayReq
     * @return
     */
    RepayOrderGrayResp repayGrayModeCheck(RepayOrderModeGrayReq repayOrderModeGrayReq);

    /**
     * 还款规则配置(目前仅适用于账期制)
     *
     * @param repayOrderConfReq
     * @return
     */
    RepayOrderConfResp repayConfig(RepayOrderConfReq repayOrderConfReq);


    /**
     * 还款规则检查（包含线上、线下的所有还款规则校验功能）
     *
     * @param repaymentCheckReq
     * @return
     */
    RepaymentCheckResp repayCheck(RepaymentCheckReq repaymentCheckReq);

    /**
     * 还款规则检查（仅支持线下还款和人工扣款）
     *
     * @param repaymentCheckReq
     * @return
     */
    RepaymentCheckResp repayCheckV2(RepaymentCheckReq repaymentCheckReq);

    /**
     * 埋点还款检查被拦截的埋点信息
     *
     * @param checkReq
     * @param checkResp
     * @return
     */
    void buildMonitorMeta(RepaymentCheckReq checkReq, RepaymentCheckResp checkResp);
    /**
     * 账期制还款规则检查
     */
    RepayBillCheckResp repayBillCheck(RepayBillCheckReq repayBillCheckReq);
}
