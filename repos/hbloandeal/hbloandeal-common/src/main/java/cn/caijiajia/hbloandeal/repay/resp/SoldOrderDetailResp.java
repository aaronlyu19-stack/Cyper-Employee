package cn.caijiajia.hbloandeal.repay.resp;

import lombok.*;

import java.util.List;

/**
 * 合作机构详情页返回
 *
 * @author hh~~
 * @date 2026-03-16
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SoldOrderDetailResp {

    /**
     * 受让方机构名称（最长20字，超出截断）
     */
    private String soldTo;

    /**
     * 受让方机构 Code
     */
    private String soldToCode;

    /**
     * 联系电话（可为空，为空时前端隐藏拨打入口）
     */
    private String contactPhone;

    /**
     * 出让时间
     */
    private String soldTime;

    /**
     * 累计已还金额（分），repayengine 直接返回
     */
    private Integer totalRepaidAmount;

    /**
     * 累计成功还款笔数
     */
    private Integer totalRepaidCount;

    /**
     * 还款记录总条数（分页用）
     */
    private Integer totalCount;

    /**
     * 总页数，前端据此判断是否还有下一页
     */
    private Integer totalPages;

    /**
     * 跑马灯文案
     */
    private String marqueeText;

    /**
     * 机构信息模块提示话术
     */
    private String institutionTip;

    /**
     * 还款记录列表（当前页）
     */
    private List<SoldRepayRecordItem> repayRecordList;

    /**
     * 最大可还款金额（分）= 总待还金额 - 累计已还金额
     */
    private Integer maxRepayAmount;

    /**
     * 底部按钮文案，如 "发起还款"
     */
    private String repayButtonText;
}
