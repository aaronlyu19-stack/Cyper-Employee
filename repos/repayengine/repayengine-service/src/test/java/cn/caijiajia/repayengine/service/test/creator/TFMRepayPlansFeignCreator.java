package cn.caijiajia.repayengine.service.test.creator;

import cn.sunline.feignclient.model.tfm.TFMRepayPlansReqFeign;
import cn.sunline.feignclient.model.tfm.TFMRepayPlansRespFeign;
import com.google.common.collect.Lists;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/3/16 15:31
 **/
public class TFMRepayPlansFeignCreator {

    public static TFMRepayPlansRespFeign creator(TFMRepayPlansReqFeign tfmRepayPlansReqFeign) {
        TFMRepayPlansRespFeign tfmRepayPlansRespFeign = new TFMRepayPlansRespFeign();
        tfmRepayPlansRespFeign.setBillNoList(tfmRepayPlansReqFeign.getBillNoList());
        tfmRepayPlansRespFeign.setBillNoList(Lists.newArrayList("stage_plan_no"));
        tfmRepayPlansRespFeign.setRespCode("S_000");
        tfmRepayPlansRespFeign.setRespDesc("Mock 成功");
        return tfmRepayPlansRespFeign;
    }
}
