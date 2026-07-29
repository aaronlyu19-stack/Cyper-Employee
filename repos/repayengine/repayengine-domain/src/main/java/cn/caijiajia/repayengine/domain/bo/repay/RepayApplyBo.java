package cn.caijiajia.repayengine.domain.bo.repay;

import cn.caijiajia.feecalculator.common.v2.bo.RepayTrialConfigsV2;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.common.vo.OffLineRepayInfo;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import com.google.common.collect.Maps;
import lombok.*;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @desc：TODO
 * @date：2019-08-02 17:07
 * @author：lujie
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayApplyBo {

    /**
     * 专用于DCP处理流程
     */
    private List<RepaymentBillHandleForDcp> repaymentBillHandleForDcpList;

    /**
     * 保存ByOrder的试算结果配置，入账试算V3时使用
     */
    @Deprecated
    private Map<String, RepayTrialConfigsV2> repayTrialConfigsV2ByOrderNo;

    /**
     * 还款单列表
     */
    List<BaseRepaymentBill> repaymentBillList;
    /**
     * 扣款单列表
     * 废弃流程：DCP，Vh3.1.0
     */
    @Deprecated
    List<DeductBill> deductBillList;

    /**
     * 资方入账后，重新获取到的最新还款计划，仅用于大地保险
     * 废弃流程：DCP
     */
    @Deprecated
    private List<StagePlanRepayComponent> dockingStagePlanComponentList;

    /**
     * 本次资方入账金额明细，仅用于大地保险、中原消金分润
     * 2021年04月12日11:37:06 取消@Deprecated注解，用于中原消金分润批扣数据入账试算时传入参数。
     */
    private List<StagePlanRepayComponent> stagePlanRepayComponentList;

    /**
     * 用户提交流⽔号（同时也作为 Bizflow 主流程的流水号），需保证唯一
     */
    private String bizSerial;

    /**
     * 轻重资产还款异步主流程bizflow的bizKey，在子流程中唤醒父流程。
     * 打包还款入账子流程最后节点使用，唤醒异步主流程，降低主动还款时效。
     * 该变量应该定义在更高层级的 ReapyContext 对象
     */
    @Deprecated
    private String parentBizKey;

    /**
     * 还款申请编号
     */
    private String repayApplyNo;
    /**
     * 还款申请时间
     */
    private LocalDateTime repayApplyDate;
    /**
     * uid
     */
    private String uid;
    /**
     * 申请还款金额
     */
    private Integer repayAmount;
    /**
     * 还款成功金额
     */
    private Integer repaySuccessAmount;
    /**
     * 还款失败金额
     */
    private Integer repayFailureAmount;
    /**
     * 还款申请版本号
     */
    private String grayVersion;
    /**
     * 还款类型
     */
    private RepayCategory repayCategory;
    /**
     * 还款方式
     */
    private RepayWay repayWay;
    /**
     * 还款进度/状态
     */
    private RepayStatus repayStatus;
    /**
     * 还款处理描述
     */
    private String repayDesc;
    /**
     * 还款请求来源
     */
    private String requestSource;
    /**
     * 还款流水凭证号(锁订单号)
     */
    private String repayLockSerial;
    /**
     * 还款标签
     */
    private String repayTag;
    /**
     * 还款分期项列表
     * 废弃流程：DCP，Vh3.1.0
     */
    private List<StagePlanItem> stagePlanItemList;
    /**
     * 支付项集合
     */
    private List<PayToolItem> payToolItemList;

    /**
     * 线下还款信息，AO_OFFLINE_PAY支付方式是有效
     */
    private List<OffLineRepayInfo> offLineRepayList;
    /**
     * 微信支付时调起支付参数
     */
    private Map<String, String> weChatParams;
    /**
     * 三方支付时调起支付参数
     */
    private Map<String, String> thirdPayParams;
    /**
     * 当前正在处理的扣款单编号
     */
    private String currentDeductBillNo;

    /**
     * 当前正在处理的还款单编号
     */
    private String currentRepaymentBillNo;
    /**
     * 当前正在处理的入账单编号
     */
    private String currentIncomeBillNo;
    /**
     * 当前正在处理的还款单元编号
     */
    private String currentRepaymentBaseBillNo;

    /**
     * 当前正在处理的扣款单列表
     */
    private List<DeductBill> currentDeductBillList;

    /**
     * 还款试算响应
     */
    private List<RepaymentDetailByDeduct> repaymentDetailByDeducts;

    /**
     * 当前正在处理的还款单编号
     * 该字段内容较重，字段命名错误，使用 {currentRepaymentBillNo} 代替
     * 废弃流程：DCP, Vh3.1.0
     */
    @Deprecated
    private BaseRepaymentBill currentRepayemntBill;
    /**
     * 扩展信息
     */
    private Map<String, String> extInfoMap;

    /**
     * 入账试算和入账接口合并后，新入账不在返回入账明细，查询后存此参数在上下文传递
     */
    private List<StagePlanRepayComponent> inComeComponentList;

    /**
     * DCP 提前还当前灰度参数
     */
    private Boolean dcpEarlyRepayCurrPlanFlag;

    /**
     * 获取扩展域信息
     */
    public Map<String, String> fetchExtInfoMap() {
        if (extInfoMap == null) {
            extInfoMap = Maps.newHashMap();
        }
        return extInfoMap;
    }

    /**
     * 通过请求 REQ构建 BO 对象*
     */
    public void buildBoFromReq(RepayApplyReq req) {
        buildBoFromReqBase(req);
        if (!CollectionUtils.isEmpty(req.getPayToolList())) {
            this.setPayToolItemList(req.getPayToolList().stream().map(item -> PayToolItem.builder()
                    .uid(req.getUid())
                    .payType(item.getPayType())
                    .payInstrumentNo(item.getPayInstrumentNo())
                    .payedAmount(0)
                    .payableAmount(item.getPayAmount())
                    .limitedAmount(item.getPayAmount())
                    .extInfoMap(item.getExtInfoMap())
                    .weChatParams(item.getWeChatParams() == null ? null : PayToolItem.WeChatPayParams.builder()
                            .bizCode(item.getWeChatParams().getBizCode())
                            .body(item.getWeChatParams().getBody())
                            .clientIp(item.getWeChatParams().getClientIp())
                            .openid(item.getWeChatParams().getOpenid())
                            .packed(item.getWeChatParams().isPacked())
                            .subject(item.getWeChatParams().getSubject())
                            .tradeType(item.getWeChatParams().getTradeType()).build())
                    .build())
                    .collect(Collectors.toList()));
        }
        if (!CollectionUtils.isEmpty(req.getStageRepayApplyList())) {
            this.setStagePlanItemList(req.getStageRepayApplyList().stream().map(item -> StagePlanItem.builder()
                    .stageOrderNo(item.getStageOrderNo())
                    .stagePlanNo(item.getStagePlanNo())
                    .stageNo(calcStageNo(item))
                    .amount(item.getAmount())
                    .build())
                    .collect(Collectors.toList()));
        }
    }

    public void buildBoFromReqBase(RepayApplyReq req) {
        this.setUid(req.getUid());
        this.setBizSerial(req.getBizSerial());
        this.setRepayAmount(req.getRepayAmount());
        this.setRepayCategory(req.getRepayCategory());
        this.setRepayWay(req.getRepayWay());
        this.setRepayTag(req.getRepayTag());
        this.setRepayStatus(RepayStatus.INIT);
        this.setRequestSource(req.getRequestSource());
        this.setGrayVersion(req.getGrayVersion());
        this.setExtInfoMap(req.getExtInfoMap());
        this.setOffLineRepayList(req.getOffLineRepayList());
    }

    private short calcStageNo(RepayApplyReq.StageRepayApply item) {
        if (item.getStageNo() == null) {
            return 0;
        }
        return item.getStageNo().shortValue();
    }
}
