package cn.caijiajia.repayengine.service.test.creator;

import cn.sunline.feignclient.model.tfb.TFBRefundNoticeReqFeign;
import cn.sunline.feignclient.model.tfb.TFBRefundNoticeRespFeign;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/3/16 15:35
 **/
public class TFBRefundNoticeFeignCreator {
    public static TFBRefundNoticeRespFeign creator(TFBRefundNoticeReqFeign tfbRefundNoticeReq) {
        TFBRefundNoticeRespFeign tfbRefundNoticeRespFeign = new TFBRefundNoticeRespFeign();
        tfbRefundNoticeRespFeign.setRespCode("S_000");
        tfbRefundNoticeRespFeign.setRespDesc("Mock 成功");
        return tfbRefundNoticeRespFeign;
    }

}
