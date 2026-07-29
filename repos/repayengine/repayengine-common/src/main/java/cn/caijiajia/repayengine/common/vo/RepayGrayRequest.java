package cn.caijiajia.repayengine.common.vo;

import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款灰度规则验证输入类,与RepayGrayConfig配合使用
 **/
@Builder
@Getter
@Setter
public class RepayGrayRequest {

    /**
     * 资产信息-支持多订单
     */
    private List<RepayAsset> repayAssetList;
    /**
     * 还款方式：主动还款、系统批扣、人工还款、线下还款
     */
    private String repayWay;
    /**
     * 请求来源
     */
    private String reqSource;
    /**
     * 用户ID
     */
    private String uid;
    /**
     * 灰度流水
     */
    private String bizSerial;


    private List<String> payTypeList;

    public static RepayGrayRequest buildRepayGrayRequest(RepayApplySubmitReq request) {
        return RepayGrayRequest.builder()
                .bizSerial(request.getBizSerial())
                .uid(request.getUid())
                .repayWay(request.getRepayWay().name())
                .reqSource(request.getRequestSource())
                .payTypeList(request.getPayItemList().stream().map(RepayApplySubmitReq.PayItem::getPayType).map(PayType::name).collect(Collectors.toList()))
                .build();
    }

    @Builder
    @Setter
    @Getter
    public static class RepayAsset {
        /**
         * 还款订单所属的资方，暂不支持多订单场景下的跨资方灰度
         */
        private String assetBank;
        /**
         * 还款订单所属的资金包
         */
        private String assetId;
        /**
         * 资产类型：轻资产、重资产
         */
        private String assetType;

        /**
         * 资产标签，可以扩展。目前取之还享花、随借随还
         */
        private String assetTag;
    }

}
