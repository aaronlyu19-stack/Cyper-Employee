package cn.caijiajia.channelcoreapi.domain.card;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;


/**
 * <pre>
 * 绑卡业务申请对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class BindCardApplyBO {

    /**
     * 渠道
     */
    @NotEmpty(message = "渠道不能为空")
    private String channel;
    /**
     * 渠道用户id
     */
    @NotEmpty(message = "渠道用户id不能为空")
    private String cuid;

    /**
     * 绑卡流水号
     */
    @NotBlank(message = "绑卡流水号不能为空")
    private String bindSerial;

    /**
     * 授信流水号
     * cuid/creditSerial有一个不能为空
     */
    private String creditSerial;

    /**
     * 姓名
     */
    @NotBlank(message = "姓名不能为空")
    private String userName;

    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    private String mobile;

    /**
     * 银行卡号
     */
    @NotBlank(message = "银行卡号不能为空")
    private String bankCardNo;

    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号不能为空")
    private String identificationNo;

    /**
     * 银行编号
     */
    private String bankNo;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 绑卡场景
     */
    @NotBlank(message = "绑卡场景不能为空")
    private BindCardScene bindScene;

    /**
     * 绑定资方
     */
    private String assetBank;

    /**
     * API_ASSET（API重资产）
     * API_LIGHT（API轻资产）
     */
    private ApiBusinessTypeEnum businessType;

    /**
     * 渠道借款试算流水号
     * 借款场景可传，如果未传则查uid最近一条借款试算记录
     */
    private String lendTrialSerial;

    /**
     * 渠道借款订单号
     * 还款场景可传
     */
    private String loanId;

    /**
     * 客户uid
     */
    private String uid;

}
