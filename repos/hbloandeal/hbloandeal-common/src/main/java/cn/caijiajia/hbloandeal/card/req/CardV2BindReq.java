package cn.caijiajia.hbloandeal.card.req;

import cn.caijiajia.hbloandeal.common.bo.UserInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 上午10:23 2018/3/20
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardV2BindReq {

    /** 用户名 */
    private String name;

    /** 身份证 */
    private String idNo;

    /** 手机号 */
    private String mobile;

    /** 验证码 */
    private String vcode;

    /** 验证码序号 */
    private String seqNo;

    /** 储蓄卡号 */
    @NotBlank(message = "卡号不能为空")
    private String cardNo;

    /** 绑卡类型 */
    private String type;

    /** 操作的key */
    private String key;

    /** 卡类型 */
    private String cardType;

    /** 卡Id */
    private String cardId;

    /** 还款提醒:信用卡 */
    private Boolean messageRemind;

    /** 还款日期:信用卡 */
    private Integer repayDay;

    /** 用户信息 */
    private UserInfo userInfo;

    /** 放款机构 */
    private String institute;

    /** 放款机构(兼容10339 ios 错误请求) */
    private String bank;

    /** assetId */
    private String assetId;

    /** 卡的银行 */
    private String cardBank;

    /** 信用卡绑卡场景 */
    private String process;

    @ApiModelProperty("卡埋点场景码")
    private String cardPointScene;

    @ApiModelProperty("卡埋点场景")
    private String cardPointProcess;

    @ApiModelProperty("卡埋点具体节点步骤")
    private String cardPointStep;

    @ApiModelProperty("卡埋点供应商")
    private String cardPointSupplier;

    @ApiModelProperty("卡埋点步骤详情")
    private String cardPointStepDetail;
}
