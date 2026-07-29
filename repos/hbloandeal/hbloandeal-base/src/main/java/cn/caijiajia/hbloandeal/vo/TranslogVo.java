package cn.caijiajia.hbloandeal.vo;

import cn.caijiajia.hbloandeal.common.bo.ColorVO;
import cn.caijiajia.hbloandeal.repay.bo.AlertInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * TranslogVo - 交易流水展示对象
 * 用于封装交易流水相关的展示信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TranslogVo {

    // 业务类型
    private String businessType;

    // 本金金额
    private String principle;

    // 交易日期
    private String transDate;

    // 交易状态码
    private String tradeStatus;

    // 交易状态描述
    private String tradeStatusDesp;

    // 订单编号
    private String orderNo;

    // 卡号后四位
    private String shortCardNo;

    // 银行名称
    private String bankName;

    // 订单描述
    private String orderDesp;

    // 交易流水ID
    private String transLogId;

    // 扣款类型（带颜色信息）
    private ColorVO deductType;

    // 订单ID
    private String orderId;

    // 详情页面URL
    private String detailUrl;

    // 代扣类型
    private String withholdType;

    // 业务描述
    private String businessDesc;

    // 渠道信息
    private String channel;

    // 组合订单标识
    private Boolean combineOrderFlag;

    // Zaimi新标识
    private Boolean zaimiNewFlag;

    // 警告信息
    private AlertInfo alertInfo;

    /**
     * 用于lastId; 还款对应数据库ID
     */
    private String transApplyId;

    /**
     * 用于lastTime;
     */
    private Date transCreateDate;

    /**
     * 还款类型:
     * BY_STAGE_PLAN("分期制"),
     * BY_AMOUNT("账期制");
     */
    private String repayType;

    /**
     * 还款申请编号
     */
    private String repayApplyNo;

    /**
     * 交易日期对应的星期几
     */
    private String transWeek;

    /**
     * 客户端跳转的页面，主要用在还享花的跳转
     */
    private String jumpUrl;

    // 预借款标记标签
    @ApiModelProperty("预借款标记label")
    private String preLoanLabel;

    // 借款产品标记标签
    @ApiModelProperty("借款标记label")
    private String productLabel;

    // 是否可跳转到还款详情页面
    @ApiModelProperty("是否可跳转还款详情")
    private boolean showDetail;

    // API订单渠道名称
    @ApiModelProperty("api订单渠道名称")
    private String apiChannelName;

    // API渠道图标URL
    @ApiModelProperty("api渠道图标")
    private String apiIcon;

    // API渠道对客户描述信息
    @ApiModelProperty("api渠道对客描述")
    private String apiDesc;

}
