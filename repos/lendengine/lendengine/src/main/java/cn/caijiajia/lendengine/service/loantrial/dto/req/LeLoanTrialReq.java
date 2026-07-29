package cn.caijiajia.lendengine.service.loantrial.dto.req;

import cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum;
import cn.caijiajia.lendengine.bo.Coupon;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 费率相关字段格式：例：36%取值：0.36
 *
 * @author limingliang
 */
@Data
public class LeLoanTrialReq {

    @NotEmpty(message = "uid 不能够为空")
    private String uid;

    private String bizSerial;

    @NotNull(message = "总期数totalStage 不能够为空")
    private Integer totalStage;

    /**
     * 对于利率满减券，试算出了减免后的金额；
     * lmlnote 基于减免后的金额重新试算时，不应该传入交易满减券
     */
    @NotNull(message = "借款本金principal 不能够为空")
    @Min(0)
    private Integer principal;

    @NotNull(message = "账户类型accountType 不能够为空")
    private String accountType;

    @NotNull(message = "产品productCd 不能够为空")
    private String productCd;

    @NotNull(message = "借款日期lendDate 不允许为空")
    private Date lendDate;

    /**
     * 用户年化定价，定价系统的配置值
     * 例：若36%，则传入0.36
     */
    @NotNull(message = "用户年化定价annualFeeRate 不能为空")
    private String annualFeeRate;

    /**
     * 可使用权益时息差计算费率
     * 如果使用权益，则此值取风险定价
     * 如果不使用权益，则此值取用户权益定价
     */
    private String feeDiffAnnualFeeRate;

    /**
     * 是否计算息差 与 feeDiffAnnualFeeRate成对存在
     */
    private boolean calDiffFee;

    @NotNull(message = "借款试算场景lendTrialScene 不能为空")
    private LendTrialSceneEnum lendTrialScene;

    /**
     * 优惠券
     */
    private Coupon coupon;

    /**
     * 资方，必传；预借款时可不传
     */
    private String bank;

    /**
     * 资产包，必传；预借款时可不传
     */
    private String assetId;

    /**
     * 资方还款计划，若有值则不再计算直接返回
     */
    private List<BankStagePlanForTrialReq> bankStagePlanForTrialReqList;

    /**
     * 周期间隔数
     */
    private Integer cycleInterval;

    /**
     * 周期间隔类型，Y: '年', M: '月', D: '日'，cycleInterval 传值时生效，不传默认是:D
     */
    private String cycleType;

    /**
     * 扩展信息
     */
    private String extInfo;

    /**
     * 动态视图场景
     */
    private String flowScene;

}
