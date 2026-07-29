package cn.caijiajia.fundcore.service.fundcore.repay.preRepay;

import cn.caijiajia.fundcore.bo.fundcorebo.PreRepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;

/**
 * @author machi
 */
public interface IPreRepayApplyCustomService {

    PreRepayResult preRepayApply(RepayTransBo repayTransBo);

}
