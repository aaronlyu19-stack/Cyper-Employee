package cn.caijiajia.channelcoreapi.domain.lend;

import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 算费借款试算业务对象
 *
 * @author liuchenglong
 * @date 2025-06-25 16:07
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class FeeCalculatorLoanTrialBO {


    /**
     * 请求流水号
     */
    private String reqSerial;

    /**
     * 用户 ID
     */
    @NotEmpty(message = "uid 不能够为空")
    private String uid;

    /**
     * 借款本金
     */
    @DecimalMin(value = "0", inclusive = false, message = "本金必须大于0")
    @NotNull(message = "借款本金principal 不能够为空")
    @Min(0)
    private Integer principal;

    /**
     * 业务类型
     */
    @NotNull(message = "业务类型businessType 不能够为空")
    private String businessType;

    /**
     * 产品组
     */
    @NotNull(message = "产品组productGroupCd 不能够为空")
    private String productGroupCd;

    /**
     * 产品
     */
    @NotNull(message = "产品productCd 不能够为空")
    private String productCd;

    /**
     * 子产品
     */
    @NotNull(message = "子产品productSubCd 不能够为空")
    private String productSubCd;

    /**
     * 借款日期
     */
    @NotNull(message = "借款日期lendDate 不允许为空")
    private Date lendDate;

    /**
     * 用户年化定价
     */
    @NotNull(message = "annualFeeRate 不能为空")
    @Max(value = 1, message = "annualFeeRate不能大于1")
    private BigDecimal annualFeeRate;

    /**
     * 资金方
     */
    private String bank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 保费切线；小数格式
     */
    private BigDecimal fundRate;

    /**
     * 总期数
     */
    @NotNull(message = "totalStage 不能够为空")
    private Integer totalStage;

    /**
     * 借款试算场景
     *
     * @see cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum
     */
    private String lendTrialScene;

    /**
     * 扩展字段
     */
    private JSONObject extInfo;

    /**
     * 试算场景（动态视图）
     */
    private String flowScene;
}
