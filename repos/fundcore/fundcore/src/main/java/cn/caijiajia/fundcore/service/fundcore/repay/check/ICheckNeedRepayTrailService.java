package cn.caijiajia.fundcore.service.fundcore.repay.check;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;

/**
 * @author liuchenglong
 * @date 2022/02/23/3:46 PM
 */
public interface ICheckNeedRepayTrailService {

    /**
     * 校验是否需要还款试算
     *
     * @param repayTransBo {@link RepayTransBo}
     * @return true:需要还款试算，false:不需要还款试算
     */
    boolean needRepayTrail(RepayTransBo repayTransBo);


    void dataMarker(RepayTransBo repayTransBo);

}
