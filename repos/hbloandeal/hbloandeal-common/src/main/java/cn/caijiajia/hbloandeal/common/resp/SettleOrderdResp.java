package cn.caijiajia.hbloandeal.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.common.resp
 * @BelongsProject: hbloandeal
 * @Description：结清订单查询返回
 * @date 6/27/23 10:54 AM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SettleOrderdResp {

    /**
     * 可开具结清证明的订单列表
     */
    private List<OrderInfo> orderInfos;

    /**
     * 没有结清订单相关提示
     */
    private String notExistOderTips;

    /**
     * 顶部滚动提示
     */
    private String cueSpeech;

    /**
     * 用户姓名
     */
    private String name;

    /**
     * 用户手机号
     */
    private String mobile;

    /**
     * 身份证号
     */
    private String identityNumber;

    /**
     * 邮箱（可修改）
     */
    private String email;

    /**
     * 邮箱小问号提示
     */
    private String emailTips;

    /**
     * 常用邮箱后缀
     */
    private List<String> emailSuffixes;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderInfo {

        /**
         * 借款金额
         */
        private String orderAmount;

        /**
         * 借款分期数
         */
        private Integer stage;

        /**
         * 放款日
         */
        private Date lendDate;

        /**
         * 结清日
         */
        private Date settledDate;

        /**
         * 订单号
         */
        private String orderNo;

    }

}
