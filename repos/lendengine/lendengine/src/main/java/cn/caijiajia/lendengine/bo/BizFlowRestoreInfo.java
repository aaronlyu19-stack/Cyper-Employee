package cn.caijiajia.lendengine.bo;

import cn.caijiajia.lendengine.common.req.ApplyLendReq;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import lombok.Data;

@Data
public class BizFlowRestoreInfo {

    private ApplyLendReq applyLendReq;

    private LendConfirmReq req;

    private String lendRecordSerial;

    private String dealType;

}
