package cn.caijiajia.repayfront.domain.bo;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.domain.dto.RepayToolCheckStageOrderInfo;
import lombok.*;

import java.util.List;

/**
 * @description: 还款支付工具检查流程上下文对象
 * @author: wuqingwu
 * @create: 2023/06/07 11:22
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayToolContext {

    private String uid;

    /**
     * 还款金额
     */
    private Integer repayAmount;

    /**
     * 还款渠道来源
     */
    private String repayResource;

    /**
     * 可用卡数量
     */
    private Integer usableCardNum;

    /**
     * 强要求支持得支付方式列表
     */
    private List<String> supportPayTypeList;

    /**
     * 上一次还款失败描述
     */
    private String failedMsg;

    /**
     * 上一次还款失败code
     */
    private String failedCode;
    /**
     * 还款入口
     */
    private String repayEntrance;

    /**
     * 订单类型
     */
    private RepayCategory repayCategory;

    /**
     * app版本号
     */
    private String appVersion;

    /**
     *
     离线包版本号
     */
    private String offlinePackageVersion;

    /**
     * app型号
     */
    private String appModel;

    /**
     * 账期号列表，支持多账期还款，账期制必传
     */
    private List<String> billNoList;

    /**
     * 订单信息列表
     */
    private List<RepayToolCheckStageOrderInfo> stageOrderInfoList;

    /**
     * 流水号，用于埋点日志
     */
    private String bizSerial;

    /**
     * 支付方式展示策略输出信息
     */
    private List<PayTypeStrategyRespBo> strategyRespBoList;
    /**
     * 策略输出：推荐支付方式是否收起
     */
    private Boolean recommendSetFold;

    /**
     * 策略输出：其他支付方式是否收起
     */
    private Boolean otherSetFold;
}
