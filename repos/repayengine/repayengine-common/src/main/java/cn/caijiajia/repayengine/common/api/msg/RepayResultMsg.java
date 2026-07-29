package cn.caijiajia.repayengine.common.api.msg;

import cn.caijiajia.repayengine.common.enums.RepayStatus;
import lombok.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 还款结果消息体
 * @description: 还款结果消息体
 * @author: wuqingwu
 * @create: 2024/09/24 16:54
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayResultMsg {

    /**
     * 业务流⽔号
     */
    private String bizSerial;
    /**
     * 申请编号
     */
    private String repayApplyNo;
    /**
     * uid
     */
    private String uid;
    /**
     * 应还金额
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
     * 处理状态
     */
    private RepayStatus repayStatus;
    /**
     * 处理描述
     */
    private String statusDesc;
    /**
     * 请求来源
     */
    private String requestSource;
    /**
     * 扩展字段内容
     */
    private Map<String,String> extInfoMap;
    /**
     * 还款时间
     */
    private Date repayDate;

    /**
     * 分期入账明细
     */
    private List<PlanIncomeInfo> planIncomeInfoList;

    /**
     * 订单号列表
     */
    private List<String> orderNoList;

    /**
     * 分期号列表
     */
    private List<String> planNoList;

}
