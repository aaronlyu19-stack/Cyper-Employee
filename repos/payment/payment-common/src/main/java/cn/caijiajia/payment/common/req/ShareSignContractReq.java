package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 共享协议签约记录请求
 *
 * @author GengZhuozhuo
 * @date 2020-09-13
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShareSignContractReq {

    /**
     * 资方code
     */
    @NotBlank(message = "shareFund 不能为空")
    private String shareFund;

    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 用户姓名
     */
    @NotBlank(message = "name 不能为空")
    private String name;

    /**
     * 用户手机号
     */
    @NotBlank(message = "mobile 不能为空")
    private String mobile;

    /**
     * 证件号码
     */
    @NotBlank(message = "certificateNo 不能为空")
    private String certificateNo;

    /**
     * 证件类型，若不传则默认是身份证类型（ID_CARD）
     */
    private String certificateType;

    @NotEmpty(message = "signContractInfos 签约信息不能为空")
    private List<SignContractInfo> signContractInfos;

    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class SignContractInfo {

        @NotBlank(message = "cardNo 不能为空")
        private String cardNo;

        @NotBlank(message = "卡对应的银行名称")
        private String bankName;

        /**
         * 卡类型值
         */
        @NotBlank(message = "cardType 不能为空")
        private CardTypeEnum cardType;

        @NotBlank(message = "contractNo 协议号不能为空")
        private String contractNo;

        /**
         * 协议签约渠道，对应枚举值：BAOFOOPAY、ALLINPAY、KUAIQIANPAY、LIANLIANPAY
         */
        @NotBlank(message = "thirdPartyChannel 签约渠道不能为空")
        private ThirdPartyChannel thirdPartyChannel;

        /**
         * 是否需要根据四要素信息从渠道方查询协议信息并校验协议号是否一致，若不一致则以支付渠道为准，如果支付渠道返回协议号为空则认为协议号无效
         * false: 不需要同步
         * true: 同步
         */
        private boolean needCheckContractNo = false;

        /**
         * 共享过来的协议号属于哪个商户号
         * 场景：京东API共享过来的协议号多个商户号之间不能共享
         */
        private String merchId;

        /**
         * 是否为更新订单表协议号操作，外部不需要传，目前只是内部更新时使用
         */
        private String updateOrderNo;
    }
}
