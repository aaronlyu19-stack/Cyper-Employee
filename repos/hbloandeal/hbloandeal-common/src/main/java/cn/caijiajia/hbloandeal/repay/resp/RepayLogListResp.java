package cn.caijiajia.hbloandeal.repay.resp;

import cn.caijiajia.hbloandeal.repay.bo.AlertInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author hh～～
 * @Description：借还记录-还款记录查询返回
 * @date 2024-01-23 19:02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayLogListResp {


    /**
     * 上次查询的之后一个时间
     */
    private Long lastTime;

    /**
     * 上次查询到的最后一个ID
     */
    private String lastId;

    /**
     * 是否有下一页
     */
    private Boolean hasNext;

    @ApiModelProperty("扩展信息，不需要任何处理，下次查询原样返回")
    private String extendInfo;

    /**
     * 还款记录列表
     */
    private List<RepayLog> repayLogList;

    /**
     * 不存在还款记录跳转信息
     */
    private NotExistLogJumpInfo notExistLogJumpInfo;

    /**
     * 不存在还款记录跳转信息
     */
    public static class NotExistLogJumpInfo {

        /**
         * 引导文案
         */
        private String guideTips;

        /**
         * 按钮名称
         */
        private String buttonName;

        /**
         * 引导跳转链接
         */
        private String jumpUrl;

        /**
         * 底图url
         */
        private String buttomPicUrl;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayLog {

        /**
         * 还款详情列表
         */
        private List<RepayDetails> repayDetails;

        /**
         * 月份标题
         */
        private String monthTitle;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayDetails {

        /**
         * 业务类型
         */
        private String businessType;


        /**
         * 标题
         */
        private String mainTitle;

        /**
         * 还款时间
         */
        private String repayTime;

        /**
         * 订单状态
         */
        private String orderStatus;

        /**
         * 订单状态描述
         */
        private String orderStatusDesc;

        /**
         * 金额信息
         */
        private String repayAmt;


        /**
         * 金额信息 分
         */
        private Integer repayAmtNum;

        /**
         * repayApplyNo;
         */
        private String repayApplyNo;

        private String transCreateMonth;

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
         * 是否可跳转还款详情
         */
        private boolean showDetail;

        /**
         * 是否ao预约记录
         */
        private Boolean aoReverse = false;

    }
}
