package cn.caijiajia.lendengine.lendapply.bizflow.dto.context;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author handian
 * @Date 2022/4/11 11:44
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditAuditBo {

    private String scene;

    private BizFlowFactEnum bizFlowFactEnum;
}
