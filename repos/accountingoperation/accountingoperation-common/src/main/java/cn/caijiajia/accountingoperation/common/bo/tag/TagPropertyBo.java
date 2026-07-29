package cn.caijiajia.accountingoperation.common.bo.tag;

import lombok.*;

import java.util.Date;

/**
 * date 2019/12/17
 * time 下午8:07
 *
 * @author lilongsheng
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class TagPropertyBo {
    /**
     * assetId
     */
    private String assetId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 分期号
     */
    private String stagePlanNo;

    /**
     * 标所属组
     */
    String tagGroup;

    /**
     * 标类型
     */
    String tagType;

    /**
     * 对价比例
     */
    private Integer priceRate;

    /**
     * 金额
     */
    private Integer amount;

    /**
     * 打标时间
     */
    private Date tagDate;

    /**
     * 备注
     */
    private String absr;

    /**
     * 项目编号
     */
    private String projectName;

    /**
     * 受让方
     */
    private String soldTo;

    /**
     * 失败原因
     */
    private String failReason;

    /**
     * 该明细状态
     */
    private String status;

    /*** 受让金额 ***/
    private Integer buyBackAmount;

    /*** 对价比例 ***/
    private Integer considerationRatio;

    /*** 归属方 ***/
    private String ownedLabel;

    /*** 分期计划数 ***/
    private Integer stagePlan;

}
