package cn.caijiajia.accountingoperation.bo;

import cn.caijiajia.accountingoperation.common.bo.AccountAdjustBo;
import cn.caijiajia.accountingoperation.domain.AccountAdjustHandleInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: Xia Yu
 * @Description: 协商还款调账记录
 * @Date:Create: in 2023/11/30 10:58
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NegotiateAdjustBo {
    /**
     * 调账工单记录
     */
    private AccountAdjustBo accountAdjustBo;

    /**
     * 调账经办信息
     */
    private AccountAdjustHandleInfo accountAdjustHandleInfo;
}
