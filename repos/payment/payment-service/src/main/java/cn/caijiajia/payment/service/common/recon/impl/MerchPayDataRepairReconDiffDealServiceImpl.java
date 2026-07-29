package cn.caijiajia.payment.service.common.recon.impl;

import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDealInput;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDealOutput;
import cn.caijiajia.payment.service.common.recon.AbstractReconDiffDealService;
import org.springframework.stereotype.Service;

/**
 * 代付数据修复
 */
@Service
public class MerchPayDataRepairReconDiffDealServiceImpl extends AbstractReconDiffDealService {

    @Override
    public ReconDiffDealOutput diffRepair(ReconDiffDealInput reconDiffDealInput) {
        return dataRepair(reconDiffDealInput);
    }

}
