package cn.caijiajia.hbloandeal.repay.bo;

import com.alibaba.fastjson.annotation.JSONType;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.*;

import java.util.List;

/**
 * 功能: AMC 弹窗信息配置
 *
 * @author 刘豪
 * @date 2025/11/4
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JSONType(serialzeFeatures = SerializerFeature.DisableCircularReferenceDetect)
public class AmcPopupInfoBo {

    /**
     * 自动确认延迟时间
     * 单位：毫秒
     */
    private Integer autoConfirmDelayTime;

    /**
     * 弹窗标题
     * 例如："智能还款服务"
     */
    private String title;

    /**
     * 弹窗副标题
     * 例如："您有已到期服务费待支付，将为您优先跳转支付"
     */
    private String subTitle;

    /**
     * 弹窗内容
     */
    private ContentInfo content;

    /**
     * 提交数据,只取第一个期次
     */
    private SubmitData submitData;

    /**
     * 所有待还数据
     */
    private  List<AmcPopupInfoBo.RepaymentItem> needPayList;

    /**
     * 确认按钮信息
     */
    private PositiveInfo positiveInfo;

    /**
     * 内容信息
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContentInfo {
        /**
         * 内容标题
         * 例如："其他服务费第1/12期"
         */
        private String title;

        /**
         * 描述信息
         * 例如："支付日09月23日"
         */
        private String description;

        /**
         * 金额
         * 例如："¥59.00"
         */
        private String amount;
    }

    /**
     * 提交数据
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubmitData {
        /**
         * 还款列表
         */
        private List<RepaymentItem> repaymentList;

        /**
         * 总金额（单位：分）
         */
        private Long totalAmount;
    }

    /**
     * 还款项
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepaymentItem {
        /**
         * 期数
         */
        private Integer stageNo;

        /**
         * 订单号
         */
        private String orderNo;

        /**
         * 待还款编号
         */
        private String pendingNo;

        /**
         * 弹窗内容
         */
        private ContentInfo content;
    }

    /**
     * 确认按钮信息
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PositiveInfo {
        /**
         * 按钮文案
         * 例如："我知道了"
         */
        private String text;
    }

}
