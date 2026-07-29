package cn.caijiajia.lendengine.common.req;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/6/8 14:39
 * @Description:
 */
@Data
@ApiModel("借款申请提交请求")
public class  LendSubmitReq extends LendBaseReq implements ILogExtend {
    /**
     * 借款卡编号
     */
    @ApiModelProperty(value = "借款卡Id")
    @NotNull(message = "lendCardId不能为空")
    private String lendCardId;

    @ApiModelProperty(value = "还款卡Id")
    private String repayCardId;
    /**
     * 放款方
     */
    @ApiModelProperty(value = "资方")
    private String assetBank;
    /**
     * 放款产品
     */
    @ApiModelProperty(value = "资金包")
    private String assetProductId;
    /**
     * 借款金额
     */
    @ApiModelProperty(value = "借款金额")
    @NotNull(message = "lendAmount不能为空")
    @Min(1)
    private Integer lendAmount;
    /**
     * 分期
     */
    @ApiModelProperty(value = "分期")
    @NotNull(message = "stage不能为空")
    @Min(1)
    private Integer stage;

    /**
     * 借款账户类型(BT,TT_CREDITED,TT_NO_CREDIT)
     * 借款获取用户数据返回值中获取
     */
    @ApiModelProperty(value = "借款账户类型(BT,TT_CREDITED,TT_NO_CREDIT)")
    private String lendAccountType;

    @ApiModelProperty(value = "优惠券Id")
    private String couponId;

    /**
     * 大字段内容
     */
    @ApiModelProperty(value = "大字段内容")
    private Map<String, Object> extField; 

    /*
     * 新流程标示
     */
    @ApiModelProperty(value = "新流程标示")
    private String token;

    /*
     * 业务类型标签
     * 如果多个用英文,隔开
     * 枚举 BizTypeTag
     */
    @ApiModelProperty(value = "业务类型标签，" +
            "如果多个用英文,隔开，" +
            "枚举 BizTypeTag")
    private String bizTypeTag;

    /**
     * 借款请求的唯一流水号，对应前台loanLifeToken
     */
    @FlowNodeBizData(type = ContextBizDataType.NO)
    @ApiModelProperty(value = "借款请求的唯一流水号，对应前台loanLifeToken")
    private String bizSerial;

    /**
     * 参考 cn.caijiajia.lendengine.constant.LendTypeCode
     */
    @ApiModelProperty(value = "借款类型")
    private String lendType;

    /**
     * 周期间隔数
     */
    @ApiModelProperty(value = "周期间隔数")
    private Integer cycleInterval;

    /**
     * 周期间隔类型，Y: '年', M: '月', D: '日'，
     * cycleInterval 和 cycleType 都传值时生效
     */
    @ApiModelProperty(value = "周期间隔类型，Y: '年', M: '月', D: '日'，cycleInterval 和 cycleType 都传值时生效")
    private String cycleType;

    /**
     * 借款降额灰度
     */
    private Boolean limitLessGrayFlag;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> map=LendengineCommonUtils.assemblingLogExtend(this);
        map.put("lendType", TradeUtils.nvl(lendType,"LOAN"));
        return map;
    }
}

