package cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author wuxiaoxing
 * @date 2022/11/5 15:34
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjRepaySubmitRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1257750877504334434L;
    private String openId;

    /**
     * 订单编号
     * 一次授信申请多次提现时必填
     */
    @NotNull(message = "‘订单编号’必填")
    private Long orderId;

    /**
     * 还款订单id
     * 还款幂等id
     */
    @NotNull(message = "‘还款订单id’必填")
    private Long repayNo;

    /**
     * 还款类型
     * 	1：正常还款，2：提前结清
     */
    @NotBlank(message = "‘还款类型’必填")
    private Integer type;

    /**
     * 还款期数
     * 期数：1,2,3...-1。-1表示所有期。
     * 只能是以上枚举值中的一种，不会出现1,2的情况。例如第一期，回传1。第二期，回传2。
     */
    @NotNull(message = "‘还款期数’必填")
    private Integer term;

    /**
     * 还款金额
     * 单位：分
     */
    @NotNull(message = "‘还款金额’必填")
    private Integer amount;

    /**
     * 还款银行卡号
     */
    @NotNull(message = "‘还款银行卡号’必填")
    private String bankCard;

    /**
     * 设备信息
     */
    private Device device;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Device {
        /**
         * 用户ip
         */
        private String ip;

        /**
         * 操作系统
         * 	Ios,android
         */
        private String os;

        /**
         * 品牌
         */
        private String brand;

        /**
         * 型号
         */
        private String model;

        /**
         * 国际移动卡用户识别码 imsi
         */
        private String imsi;

        private String imei;

        /**
         * mac地址
         */
        private String mac;

        /**
         * 设备id
         * 设备唯一标识 udid
         */
        private String deviceId;

        /**
         * 纬度
         */
        private String lat;

        /**
         * 经度
         */
        private String lon;

        /**
         * app版本
         */
        private String appVersion;

        /**
         * 	操作系统版本
         */
        private String osVersion;

        /**
         * ios设备独有的广告标识符
         */
        private String idfa;

    }
}
