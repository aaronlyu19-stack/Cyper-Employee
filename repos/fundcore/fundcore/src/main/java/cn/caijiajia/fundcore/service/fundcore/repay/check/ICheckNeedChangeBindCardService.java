package cn.caijiajia.fundcore.service.fundcore.repay.check;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.standard.bo.ChangeRepayCardResult;

/**
 * @author machi
 */
public interface ICheckNeedChangeBindCardService {

    /**
     * 是否需要变更还款卡
     * @param repayTransBo
     * @return
     */
    ChangeRepayCardResult changeRepayCard(RepayTransBo repayTransBo);
}
