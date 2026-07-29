package cn.caijiajia.hbloandeal.lend.v2.confirmlend;

import cn.caijiajia.hbloandeal.insure.req.InsureLendReq;
import cn.caijiajia.hbloandeal.insure.req.TyingLendReq;
import cn.caijiajia.hbloandeal.lend.v3.EquityInfo;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.lend.v3.VipInfo;
import cn.caijiajia.lendengine.common.bo.CorporateCardInfoBo;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

import java.util.HashMap;
import java.util.Map;

/**
 * ConfirmLendV2Req - confirmLendReq
 *
 * @author: huang_jiangling
 * @date: 2019/11/7
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConfirmLendV2Req {

    @ApiModelProperty("连续借款时传入，关联的主借款流程的loanLifeToken")
    private String parentLoanLifeToken;

    @NotBlank(message = "借款生命周期不能为空")
    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("用户id（客户端不用传）")
    private String uid;

    @ApiModelProperty("借款金额")
    private Integer lendAmount;

    @ApiModelProperty("期数")
    private Integer stage;

    @ApiModelProperty("还款方式")
    private String repaymentWayType;

    @ApiModelProperty("借款卡ID")
    private String lendCardId;

    @ApiModelProperty("还款卡ID")
    private String repayCardId;

    @ApiModelProperty("优惠券")
    private String couponId;

    @ApiModelProperty("借款用途")
    private Map<String, String> lendPurposeMap;

    @ApiModelProperty("借款用途")
    private String lendPurposeLabel;

    @ApiModelProperty("借款所在地")
    private Map<String, String> lendLocationMap;

    @ApiModelProperty("借款所在地")
    private String lendLocationLabel;

    @ApiModelProperty("用户职业")
    private HashMap<String, String> userProfessionMap;

    @ApiModelProperty("保险参数")
    private InsureLendReq insureLendReq;

    @ApiModelProperty("搭售参数")
    private TyingLendReq tyingBoParams;

    @ApiModelProperty("seqNo")
    private String seqNo;

    @ApiModelProperty("vcode码")
    private String vcode;

    @ApiModelProperty("交易密码流水")
    private String otpSerial;

    @ApiModelProperty("信息采集事件")
    private String event;

    @ApiModelProperty("信息采correlationId")
    private String correlationId;

    /**
     * 信息采集traceid
     */
    @JSONField(name = "traceid")
    private String traceId;

    @ApiModelProperty("放款产品")
    private String productCd;

    @ApiModelProperty(" 用户选中的婚姻状况")
    private Map<String, String> marriageStatus;

    @ApiModelProperty("用户选中的收入状况")
    private Map<String, String> income;

    @ApiModelProperty("用户选中的公司信息")
    private String company;

    @ApiModelProperty("放款资方")
    private String assetBank;

    @ApiModelProperty("借款倒计时唯一流水号")
    private String bizSerial;

    @ApiModelProperty("借款触发场景")
    private LendSchemeSceneEnum scene;

    @ApiModelProperty("是否是代理兜底（网络不畅发生502的情况）")
    private boolean proxyDefault;

    @ApiModelProperty("是否是预借款代理")
    private int preLendProxy;

    @ApiModelProperty("购买会员信息")
    private VipInfo vipInfo;

    @ApiModelProperty("众安保险回溯码: 仅众安开户成功后传")
    private String backtrackingCode;

    @ApiModelProperty("对公打款标识(默认为false)")
    private boolean corporatePaymentFlag;

    @ApiModelProperty(value = "对公卡信息（暂时透传，后期需要使用商户代码映射），若对公打款标识为true，则必传")
    private CorporateCardInfoBo corporateCardInfoBo;

    @ApiModelProperty("借款5.0标识")
    private Boolean lendV5Flag;

    @ApiModelProperty("借款流程版本")
    private String lendProcessVersion;

    @ApiModelProperty("学历状况")
    private Map<String, String> academic;

    @ApiModelProperty("权益勾选信息")
    private EquityInfo equityInfo;
}
