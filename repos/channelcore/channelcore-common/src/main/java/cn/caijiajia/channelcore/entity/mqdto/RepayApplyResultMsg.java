package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.PayResultItem;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.msg.PlanRepayEnhanceDetail;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
public class RepayApplyResultMsg extends RabbitRequestBody {
    private static final long serialVersionUID = -3331826671450345112L;
    private String uid;

    /**
     * 提交流⽔号「还款申请传入」
     */
    private String bizSerial;

    /**
     * 流水号「repayEngine生成」
     */
    private String repayApplyNo;

    /**
     * 还款类型
     */
    private RepayType repayType;

    /**
     * 还款类型
     */
    private RepayCategory repayCategory;

    /**
     * 还款方式
     */
    private RepayWay repayWay;

    /**
     * repayTag
     */
    private String repayTag;

    /**
     * 请求来源
     */
    private String requestSource;

    /**
     * 锁单序列号
     */
    private String lockSerial;

    /**
     * 成功扣款金额
     */
    private Integer successAmount;

    /**
     * 失败扣款金额
     */
    private Integer failureAmount;

    /**
     * 状态
     */
    private RepayStatus status;

    /**
     * 是否被拆分扣款
     */
    private Boolean repayApplySplit;

    /**
     * 还款处理完成时间
     */
    private Date finishedTime;

    /**
     * 订单列表
     */
    private List<String> stageOrderNoList;

    /**
     * 订单分期列表
     */
    private List<String> stagePlanNoList;

    /**
     * 扣款失败标准codelist，扣款单扣款失败时有值。
     */
    private List<String> standardCodeList;

    /**
     * 支付工具支付详情
     */
    private List<PayResultItem> payResultItemList;
    /**
     * 还款入账明细
     */
    private List<PlanRepayDetail> repayDetailList;

    /** 还款入账后客户账详情，以本次还款后的订单为维度 */
    private List<PlanRepayEnhanceDetail> repayEnhanceDetailList;

    /**
     * 消息
     */
    private String message;
    /**
     * 本次还款减免金额
     */
    private Integer reduceAmount;
    /**
     * 本次还款返现金额
     */
    private Integer rebackAmount;
    /**
     * 本次还款返现渠道
     * DEBIT_CARD 银行卡
     * DEBIT  溢缴款
     */
    private String rebackChannel;

    /**
     * 本次还款返现银行卡号（如有）
     */
    private String rebackCardNo;

    /**
     * 渠道
     */
    private String repayChannel;

    /**
     * 场景码
     */
    private String sceneCode;

    /**
     * 扩展信息，该字段不可随意传值，必须和repayengine进行业务约定
     */
    private Map<String, String> extInfoMap;
}
