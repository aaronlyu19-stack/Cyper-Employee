package cn.caijiajia.repayengine.service.repay;

import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplyResp;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplyResultOutput;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplySubmitInput;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplySubmitOutput;

/**
 * @author liMingLiang
 * @date 2018/11/28
 */
public interface IRepayApplySubmitService {
    /**
     * 还款申请提交
     */
//    @Deprecated
//    RepayApplySubmitOutput repayApplySubmit(RepayApplySubmitInput input, RepayApplySubmitReq req);

    /**
     * 通过指定的 Bizflow 流程 Key 调起还款申请处理流程 目前还享化还款是通过此类入口调起
     *
     * @param bizKey - Bizflow 流程图
     * @param req
     */
    RepayApplyResp repayApplyByBizFlow(String bizKey, RepayApplyReq req);

    /**
     * 还款申请结果查询
     */
    RepayApplyResultOutput repayApplyResult(String repayApplyNo, String bizSerial);

    /**
     * 轻资产还款申请提交
     */
    RepayApplySubmitOutput lightAssetRepayApplyBizFlow(String bizKey, RepayApplySubmitInput input, RepayApplySubmitReq req);

    /**
     * 重资产还款申请提交
     */
    RepayApplySubmitOutput heavyAssetRepayApplyBizFlow(String bizKey,RepayApplySubmitInput input, RepayApplySubmitReq req);

    /**
     * 重资产还款申请提交 Vh3.1.0
     */
    RepayApplySubmitOutput heavyAssetRepayApplyBizFlow310(RepayApplySubmitInput input, RepayApplySubmitReq req);

    RepayApplySubmitOutput heavyAssetOrderRepayApplyBizFlow(String bizKey, RepayApplySubmitInput input, RepayApplySubmitReq req);

    RepayApplySubmitOutput heavyAssetV4RepayApplyBizFlow(String bizKey, RepayApplySubmitReq req);

    /**
     * 轻资产同步还款申请提交 Vl3.2.0
     */
    RepayApplySubmitOutput lightAssetSyncRepayBizFlow(RepayApplySubmitInput input, RepayApplySubmitReq req);
}
