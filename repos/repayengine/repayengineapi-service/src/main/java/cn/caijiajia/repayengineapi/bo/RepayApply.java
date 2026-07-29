package cn.caijiajia.repayengineapi.bo;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import lombok.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 还款单
 * @description:
 * @author: wuqingwu
 * @create: 2024/09/25 16:01
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayApply {
    /**
     * 还款项集合
     */
    List<RepayApplyStagePlanItem> stagePlanItemList;
    /**
     * 支付项集合
     */
    List<RepayApplyPayItem> payItemList;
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
     * 还款类型
     */
    private RepayCategory repayType;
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
     * 还款途径
     */
    private RepayWay repayWay;
    /**
     * 还款流水凭证号
     */
    private String repayLockSerial;
    /**
     * 扩展字段内容
     */
    private Map<String,String> extInfoMap;
    /**
     * 还款成功金额
     */
    private Integer repaySuccessAmount;
    /**
     * 还款失败金额
     */
    private Integer repayFailureAmount;
    /**
     * 还款时间
     */
    private Date repayDate;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
}
