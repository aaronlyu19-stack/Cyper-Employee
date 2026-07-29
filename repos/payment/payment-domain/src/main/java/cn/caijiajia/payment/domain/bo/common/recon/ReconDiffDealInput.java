package cn.caijiajia.payment.domain.bo.common.recon;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReconDiffDealInput {

    /**
     * 交易类型
     */
    private TransType transType;

    /**
     * 差异明细
     */
    private List<ReconDiffDetailBo> reconDiffDetailBoList;

    private EntityTypeEnum entityTypeEnum;

}
