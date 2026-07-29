package cn.caijiajia.fundcore.service.fundcore.repay.pay;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.payment.common.req.MulShareInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * 用于处理三方分账，实时获取分账金额, 默认实现参考{@link cn.caijiajia.fundcore.service.fundcore.repay.pay.impl.CommonRepayService}
 */
public interface IRepaySplitAccountService {

    List<Integer> repaySplitAmount(RepayReq repayReq);

    default List<MulShareInfo> mulShareInfos(RepayTransBo repayTransBo) {
        return new ArrayList<>();
    }

}
