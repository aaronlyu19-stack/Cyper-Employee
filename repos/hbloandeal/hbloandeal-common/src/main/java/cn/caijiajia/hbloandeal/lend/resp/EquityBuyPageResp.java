package cn.caijiajia.hbloandeal.lend.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 权益购买页返回信息
 *
 * @author: 黄昊
 * @date: 2025/7/14 9:53 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EquityBuyPageResp {

    /**
     * 返回code码
     */
    private Integer code;

    /**
     * code码对应信息
     */
    private String message;


    /**
     * 权益购买状态
     */
    private String equityBuyStatus;


    /**
     * 借款信息
     */
    private LendInfo lendInfo;

    /**
     * code码对应跳转链接
     */
    private String jumpUrl;

    /**
     * 权益购买页组件（未购买页）
     */
    private List<LayoutComponent> equityBuyLayoutComponent;

    /**
     * 权益开通页组件（购买后跳转的页面）
     */
    private List<LayoutComponent> equityOpenLayoutComponent;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendInfo {

        /**
         * 该笔订单借款流水号
         */
        private String loanLifeToken;

        /**
         * 借款金额
         */
        private Integer lendAmount;

        /**
         * 借款期数
         */
        private Integer stage;

        /**
         * 权益息差金额 分
         */
       private Integer equityReliefFee;

        /**
         * 曝光会员类型
         */
        private String exposeVipProductClass;

        /**
         * 曝光会员token
         */
        private String exposeVipToken;

        /**
         * 对客利率信息，X+权益中给前端，传给权益系统获取权益方案
         */
        private BigDecimal customerIRRPreposition;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LayoutComponent {

        /**
         * 组件类型
         */
        private String componentType;

        /**
         * 组件key
         */
        private String componentKey;

        /**
         * 组件顺序
         */
        private String componentOrder;

        /**
         * 组件名称
         */
        private String componentName;

        /**
         * 组件配置信息 data信息由代码组装
         */
        private ComponentData componentData;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ComponentData {
        /**
         * 业务数据
         */
        private Object data;
    }

}
