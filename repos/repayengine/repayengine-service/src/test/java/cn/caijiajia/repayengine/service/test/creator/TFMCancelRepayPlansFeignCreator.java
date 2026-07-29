package cn.caijiajia.repayengine.service.test.creator;

import cn.sunline.feignclient.model.tfm.TFMCancelRepayPlansReqFeign;
import cn.sunline.feignclient.model.tfm.TFMCancelRepayPlansRespFeign;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/3/16 15:34
 **/
public class TFMCancelRepayPlansFeignCreator {

    public static TFMCancelRepayPlansRespFeign creator(TFMCancelRepayPlansReqFeign tfmCancelRepayPlansReq) {
        TFMCancelRepayPlansRespFeign tfmCancelRepayPlansRespFeign = new TFMCancelRepayPlansRespFeign();
        tfmCancelRepayPlansRespFeign.setRespCode("S_000");
        tfmCancelRepayPlansRespFeign.setRespDesc("Mock 成功");
        return tfmCancelRepayPlansRespFeign;
    }
}
