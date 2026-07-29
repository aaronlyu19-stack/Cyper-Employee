package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.bo.RefundTrialBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * date 2020/2/14
 * time 下午6:35
 *
 * @author lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefundTrialAOResp {
    private List<RefundTrialBo> refundTrialBos;
}
