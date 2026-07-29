package cn.caijiajia.lendengine.service.lendapply;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/5/17 10:36
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendApply {

    /**
     * 申请编号
     */
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String lendApplyNo;
    /**
     * 用户编号
     */
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    /**
     * 业务主键
     */
    private String bizSerial;

    /**
     * 根业务主键
     */
    private String parentBizSerial;
    /**
     * 核心订单号
     */
    private String orderNo;
    /**
     * 业务类型：余额代偿，借现金
     */
    private BizTypeCode bizType;
    /**
     * 借款类型：预借款，借款
     */
    private LendTypeCode lendType;
    /**
     * 借款卡编号
     */
    private String lendCardId;
    /**
     * 还款卡编号
     */
    private String repayCardId;
    /**
     * 放款资方产品
     */
    private String assetProductId;
    /**
     * 放款方
     */
    private String assetBank;
    /**
     * 申请时间
     */
    private Date applyTime;
    /**
     * 申请状态
     */
    private LendApplyStatus applyStatus;
    /**
     * 状态说明
     */
    private String statusDesc;
    /**
     * 分期数
     */
    private Integer stage;
    /**
     * 申请来源：h5,app,外呼等
     *
     * @see {@link cn.caijiajia.lendengine.common.constant.LendSourceCode}
     */
    private String source;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 借款用途
     */
    private String lendPurpose;
    /**
     * 计息方式
     */
    private String interestType;
    /**
     * 费率
     */
    private BigDecimal feeRate;

    /**
     * 放款金额
     */
    private Integer lendAmount;

    /**
     * 真实账户类型 accountype
     */
    private String accountType;

    /**
     * 借款利率
     */
    private BigDecimal lendFeeRate;

    /**
     * 客户IRR
     */
    private BigDecimal customerIrr;

    /**
     * 优惠券Id
     */
    private String couponId;

    /**
     * 优惠券类型
     */
    private String couponType;

    private Date createdAt;

    private String bizTypeTag;

    /**
     * 大字段码
     */
    private Map<String, Object> extField;

    /**
     * 被hold住的时间的时间点
     */
    private Date holdTime;

    /**
     * 客户订单号
     */
    private String cusOrderNo;

    /**
     * 扩展表extNo
     */
    private String extNo;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 断直连模式
     */
    private String cutLineMode;

}
