package cn.caijiajia.channelcore.difference.fql.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.fql.entity.webvo.ExtendInfo;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 授信请求
 *
 * @author admin
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlCreditApplyRequest extends RestFulRequestBody {


    private static final long serialVersionUID = -4426767348005188319L;
    /**
     * 合作方用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String openId;

    /**
     * 用户姓名
     */
    @NotBlank(message = "用户姓名不能为空")
    private String name;

    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号不能为空")
    private String creditId;

    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    private String mobile;

    /**
     * 学历水平
     */
    @NotBlank(message = "学历水平不能为空")
    private String collegeLevel;

    /**
     * 授信/交易拓展信息
     */
    @NotBlank(message = "授信拓展信息不能为空")
    private String extendInfo;

    private ExtendInfo extendInfoObj;

    /**
     * 授信选填信息
     */
    private String selectInfo;
    private SelectInfo selectInfoObj;

    /**
     * 授信选填信息
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SelectInfo {

        /**
         * 绑定银行卡号(储蓄卡
         */
        private String cardNo;

        /**
         * 所绑银行卡预留手机号
         */
        private String cardMobile;

        /**
         * 银行编码
         */
        private String bankCode;
    }

}
