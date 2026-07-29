package cn.caijiajia.channelcore.entity.webvo.defaults.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.enums.Indicator;
import lombok.*;
import lombok.experimental.Tolerate;

import javax.validation.constraints.NotBlank;

/**
 * @author xun.wang
 * @description BindCardRequest
 * @date 2020/7/17 11:26 上午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
public class BindCardRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 6554719773038794469L;
	private String mobile;//	用户注册手机号	String	N	前置绑卡场景下必填，前置绑卡可以没有请求流水号
    @NotBlank(message = "用户id不能为空")
    private String userId;//	合作方用户ID	String	Y
    @NotBlank(message = "请求流水号")
    private String requestNo;//请求流水号	String	Y
    @NotBlank(message = "卡号不能为空")
    private String bankCard;//卡号-卡号（完整卡号）
    @NotBlank(message = "姓名不能为空")
    private String userName;//用户姓名
    @NotBlank(message = "身份证号不能为空")
    private String idNumber;//身份证号
    @NotBlank(message = "银行预留手机号不能为空")
    private String userMobile;//银行预留手机号
    @NotBlank(message = "卡类型不能为空")
    private String cardType;// 卡类型   DEBIT：储蓄卡   CREDIT：信用卡

    private Integer cardLimit;
    private String  bankAddress;//开户行地址
//    @NotBlank(message = "银行编号不能为空")
    private String bankNo;//银行编号-银行卡开户行（例如：ICBC,CMB等）,还呗支持的银行列表见附录
//    @NotBlank(message = "银行名称不能为空")
    private String bankName;//银行名称


    private String assetBank;//签约资方

    private String businessType;//业务类型 枚举：API_ASSET（API重资产）、API_LIGHT（API轻资产）

    private String assetId;
    /**
     * 检查验证码间隔
     */
    private boolean checkVcodeInterval = true;

    /**
     * 授信流水号
     */
    private String applyNo;

    /**
     * 场景
     * CARD 绑卡
     * LEND 借款
     * REPAY 还款
     */
    private String scene;

    // 借款试算编号
    private String lendTrialSerial;

    /**
     * 无uid绑卡
     */
    private Indicator bindCardWithoutUid;

    @Tolerate
    public BindCardRequest(){}

}
