package cn.caijiajia.lendengine.lendapply.service.risk.dto;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.audit.LeLoanAuditStatusEnum;
import cn.caijiajia.lendengine.lendapply.util.valextend.ValueExtend;
import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class LeLendReAuditResp {

    /**
     * 状态
     */
    private ValueExtend<LeLoanAuditStatusEnum> status;

    /*
     *拒绝原因
     */
    private String refuseReason;

}
