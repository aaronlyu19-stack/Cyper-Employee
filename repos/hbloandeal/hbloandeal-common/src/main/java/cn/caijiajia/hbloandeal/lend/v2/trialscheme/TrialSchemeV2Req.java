package cn.caijiajia.hbloandeal.lend.v2.trialscheme;

import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.hbloandeal.lend.v3.ConvenientBizSceneEnum;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.Date;
import java.util.List;

/**
 * 试算接口入参；
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrialSchemeV2Req {

    @NotBlank(message = "借款生命周期不能为空")
    @ApiModelProperty("借款生命周期")
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String loanLifeToken;

    @ApiModelProperty("用户id（客户端不用传）")
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    @NotEmpty(message = "借款金额不能为空！")
    @ApiModelProperty("借款金额")
    private Integer lendAmount;

    @NotEmpty(message = "期数不能为空")
    @ApiModelProperty("期数")
    private Integer stage;

    @NotBlank(message = "还款方式不能为空")
    @ApiModelProperty("还款方式")
    private String repaymentWayType;

    @ApiModelProperty("借款类型")
    private String lendType;

    @ApiModelProperty("借款卡Id")
    private String lendCardId;

    @ApiModelProperty("还款卡Id")
    private String repayCardId;

    /**
     * 客户端第一调用试算接口，该值传值为null，服务端返回优惠券列表，并默认选择第一个；
     * 该字段和couponId字段，在第一次试算调用后的传值，就根据用户的优惠券选择来决定；
     */
    @ApiModelProperty("是否使用优惠券")
    private Boolean useCoupon;

    @ApiModelProperty("优惠券ID")
    private String couponId;

    @ApiModelProperty("保险是否重新试算")
    private boolean disableInsure;

    @ApiModelProperty("轻资产资金包")
    private String lightOfBankAndAssetId;

    @ApiModelProperty("试算场景")
    private LendSchemeSceneEnum scene;

    @ApiModelProperty("试算接口调用场景")
    private String trialSchemeSubScene;

    @ApiModelProperty("倒计时借款最近数据落表时间")
    private Date countDownCreateTime;

    @ApiModelProperty("倒计时是否触发路由。倒计时弹窗试算一定触发路由")
    private boolean countDownSchemeRoute;

    @ApiModelProperty("优惠券列表")
    private List<CouponInfoVo> couponInfoVos;

    @ApiModelProperty("第一次触发借款试算:当前流程，用户退出当前借款流程需重新计算")
    private Boolean firstLendScheme;

    @ApiModelProperty("借款流程转换唯一标识")
    private String lendConvertToken;

    @ApiModelProperty("极速借款业务场景")
    private ConvenientBizSceneEnum convenientBizSceneEnum;

    @ApiModelProperty("是否勾选会员产品")
    private Boolean selectVipProduct;

    @ApiModelProperty("会员产品编码")
    private String vipProductCode;

    @ApiModelProperty("还款计划页面是否展示会员栏位")
    private Boolean showRepayVipItem;

    @ApiModelProperty("金额超出范围二次路由标识")
    private Boolean amountOverSecondReRouteFlag;

    @ApiModelProperty("借款5.0标识")
    private Boolean lendV5Flag;

    @ApiModelProperty("借款耗时流水:内部使用")
    private String costTrackBizId;

    @ApiModelProperty("借款流程版本")
    private String lendProcessVersion;

    @ApiModelProperty("用户是否勾选权益")
    private Boolean hasSelectedEquity;

    @ApiModelProperty("当前次试算是否是切换权益调用")
    private Boolean equitySwitch;

    @ApiModelProperty("权益勾选所在步骤")
    private String equitySelectStep;

    @ApiModelProperty("用户当前是否勾选会员，展示权益场景情况下用来判断回收会员券")
    private Boolean hasSelectedVip;

    @ApiModelProperty("当前次试算是否是连续借款试算，连续借款试算时候传入")
    private Boolean continueLend;
}
