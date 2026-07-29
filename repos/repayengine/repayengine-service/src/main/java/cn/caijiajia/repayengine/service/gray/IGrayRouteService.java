package cn.caijiajia.repayengine.service.gray;

import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplySubmitInput;

import java.util.List;
import java.util.Map;

public interface IGrayRouteService {


    /**
     * 是否允许使用V3试算接口，如果不允许则需要使用V2试算接口
     * 如果要求必须使用V3 试算接口，则抛出异常，拒绝试算
     *
     * @param repayTrialReq
     * @return
     */
    boolean checkGray2RepayTrialV3Supported(RepayTrialReq repayTrialReq);

    /**
     * 是否允许使用V3试算接口，如果不允许则需要使用V2试算接口
     * 如果要求必须使用V3 试算接口，则抛出异常，拒绝试算
     *
     * @param assetIdList
     * @return
     */
    boolean checkGray2RepayTrialV3Supported(List<String> assetIdList);


    Boolean switchForRepayAny(String uid, List<String> stageOrderNoList);

    /**
     * 提前结清相关配置更新为资金配置中心的取值
     *
     * @param orderWrappers 订单信息列表
     */
    void refreshOrderAssetFeeRule(List<StageOrderWrapper> orderWrappers);


    @Deprecated
    List<StageOrderWrapper> refreshStageOrderWrapperList(List<StageOrderWrapper> orderWrappers);

    /**
     * 资方利率上限配置更新为资金配置中心的取值
     *
     * @param orderWrappers 订单信息列表
     */
    void refreshOrderAssetFeeLimit(List<StageOrderWrapper> orderWrappers);

    /**
     * 通过资金配置中心更新订单的资方配置-根据灰度接口条件
     */
    void refreshOrderAssetAttributeByGrayApi(String uid, List<StageOrderWrapper> stageOrderWrapperList);

    /**
     * 配合航母计划及新算费改造进行灰度控制
     *
     * @param uid
     * @param orderType STAGE-分期制  BILL-账期制
     */
    boolean switchForGrayRepayTrial(String uid, String orderType);


    /**
     * 还款提交时信息预处理，包括参数补充与灰度规则验证
     * 除非兼容上游需要，否则不要在此方法内部访问数据库
     *
     * @param req
     */
    void preRepayApply(RepayApplySubmitReq req);

    boolean checkFreeRepay(String uid, List<String> orderNoList);

    /**
     * 校验是否正常v3试算，重资产全部支持。
     * @param repayTrialReq
     * @return
     */
    boolean checkRepayTrialV3(RepayTrialReq repayTrialReq);

}
