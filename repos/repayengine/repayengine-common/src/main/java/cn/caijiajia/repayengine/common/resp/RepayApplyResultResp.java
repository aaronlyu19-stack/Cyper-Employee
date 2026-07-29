package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.vo.StagePlanItemVo;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author houjun
 * @date 2018/12/8 07:29
 */
@Getter
@Setter
@Builder
@ApiModel(description = "还款申请结果查询")
@NoArgsConstructor
@AllArgsConstructor
public class RepayApplyResultResp implements ILogExtend {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("提交流⽔号「还款申请传入」")
    private String bizSerial;

    @ApiModelProperty("流水号「repayEngine生成」")
    private String repayApplyNo;

    @ApiModelProperty("锁单序列号")
    private String lockSerial;

    @ApiModelProperty("还款类型")
    private RepayType repayType;

    @ApiModelProperty("还款方式")
    private RepayWay repayWay;

    @ApiModelProperty("repayTag")
    private String repayTag;

    @ApiModelProperty("还款金额")
    private Integer repayAmount;

    @ApiModelProperty("成功扣款金额")
    private Integer successAmount;

    @ApiModelProperty("失败扣款金额")
    private Integer failureAmount;

    @ApiModelProperty("当前还款状态")
    private RepayStatus status;

    @ApiModelProperty("是否被拆分扣款")
    private Boolean repayApplySplit;

    @ApiModelProperty("请求来源")
    private String requestSource;

    @ApiModelProperty("订单列表")
    private List<String> stageOrderNoList;

    @ApiModelProperty("订单分期列表")
    @Deprecated
    private List<String> stagePlanNoList;

    @ApiModelProperty("还款项集合")
    private List<StagePlanItemVo> stagePlanItemList;

    @ApiModelProperty("还款入账明细")
    private List<StagePlanVo> repayDetailList;

    /**
     * refund_bill、rebate_bill中的返现金额sum
     */
    @ApiModelProperty("本次还款返现金额：包括提前结清返现和优惠返现总额")
    private Integer rebackAmount;

    /**
     * 本次还款返现卡号：本次还款返现银行卡号（如有）
     */
    @ApiModelProperty("本次还款返现卡号：本次还款返现银行卡号（如有）")
    private String rebackCardNo;

    /**
     * refund_bill、rebate_bill中的返现渠道（同一笔交易一致）
     */
    @ApiModelProperty("本次还款返现渠道：包括提前结清返现和优惠返现渠道，两者一致")
    private String rebackChannel;
    /**
     * loancore接口查询返回。settleReduceAmount
     */
    @ApiModelProperty("订单减免金额，并不一定是本次还款的减免金额，而是本次还款订单的累计减免金额")
    private Integer reduceAmount;

    /**
     * 扣款单失败的标准码集合
     */
    @ApiModelProperty("扣款单失败的标准码集合")
    private List<String> standardCodeList;
    /**
     * 扣款单失败的标准话术集合
     */
    @ApiModelProperty("扣款单失败的标准话术集合")
    private List<String> standardMessageList;

    @ApiModelProperty("扣款失败原始原因")
    private String message;

    @ApiModelProperty("扩展信息，该字段不可随意传值，必须和repayengine进行业务约定")
    private Map<String, String> extInfoMap;


    @ApiModelProperty("还款申请时间")
    private Date createAt;

    @ApiModelProperty("还款申请更新时间")
    private Date updateAt;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> map = Maps.newHashMap();
        map.put("noneResult", StringUtils.isBlank(uid));
        return map;
    }
}
