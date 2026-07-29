package cn.caijiajia.payment.service.common.recon;

import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDealInput;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDealOutput;

public interface IReconDiffDealService {

    /**
     * 差异修复
     *
     * @param reconDiffDealInput
     * @return
     */
    ReconDiffDealOutput diffRepair(ReconDiffDealInput reconDiffDealInput);

}
