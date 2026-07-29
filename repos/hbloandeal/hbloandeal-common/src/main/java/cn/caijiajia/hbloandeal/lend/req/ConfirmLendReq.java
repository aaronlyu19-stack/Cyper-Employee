package cn.caijiajia.hbloandeal.lend.req;

import cn.caijiajia.hbloandeal.common.constant.LendTagEnum;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.insure.req.InsureLendReq;
import cn.caijiajia.hbloandeal.insure.req.TyingLendReq;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 借款提交
 * @author wangtingting
 * */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConfirmLendReq {

    @ApiModelProperty("用户ID")
    private String uid;

    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("借款金额")
    private Integer lendAmount;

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

    @ApiModelProperty("借款卡ID")
    private String lendCardId;

    @ApiModelProperty("还款卡ID")
    private String repayCardId;

    @ApiModelProperty("期数")
    private Integer stage;

    @ApiModelProperty("资方token")
    private String bankInfoToken;

    @ApiModelProperty("保险参数")
    private InsureLendReq insureLendReq;

    @ApiModelProperty("搭售参数")
    private TyingLendReq tyingLendReq;

    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("还款方式")
    private String repaymentWayType;

    @ApiModelProperty("资方")
    private String banks;

    @ApiModelProperty("放款产品")
    private String assetIds;

    @ApiModelProperty("借款类型")
    private String lendType;

    @ApiModelProperty("账户类型")
    private String lendAccountType;

    @ApiModelProperty("还呗代偿-借款流水号")
    private String preferredOrderId;

    @ApiModelProperty("信用卡还款方式的标志（目前仅有还呗代偿和还呗无忧的标志）")
    private LendTagEnum lendTagEnum;

    @ApiModelProperty("全部借出标志")
    private boolean allLoanFlag = false;

    @ApiModelProperty("用户职业")
    private HashMap<String,String> userProfessionMap;

    @ApiModelProperty("交易密码流水")
    private String otpSerial;

    @ApiModelProperty("信息采集事件")
    private String event;

    @ApiModelProperty("信息采correlationId")
    private String correlationId;

    /**
     * 信息采集traceid
     */
    @JSONField(name="traceid")
    private String traceId;

    @ApiModelProperty("公司名")
    private String company;

    @ApiModelProperty("收入")
    private HashMap<String,String> income;

    @ApiModelProperty("婚姻状态")
    private HashMap<String,String> marriageStatus;

    public boolean hasCouponId() {
        return StringUtils.isNotEmpty(this.couponId) && !CommonConstants.NO_USE_COUPON.equals(this.couponId);
    }
    //是否有二次路由和拆单
    public boolean isReRouteOrSplitOrder(){
        return StringUtils.isNotEmpty(this.bankInfoToken);
    }

    @ApiModelProperty("是否已经设置快捷交易:是、否")
    private String setUpQuickTrade;

    @ApiModelProperty("是否支持快捷交易:是、否")
    private String supportQuickTrade;

    @ApiModelProperty("是否是代理兜底（网络不畅发生502的情况）")
    private  boolean proxyDefault;
}
