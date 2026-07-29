package cn.caijiajia.accountingoperation.common.bo;

import cn.caijiajia.accountingoperation.common.constants.Constants;
import com.google.common.collect.Lists;
import lombok.Data;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author yuyizhao
 */
@Data
public class RefundConfigBo {
    /*** 退款附件路径 ***/
    private String attachmentFolderPath;
    /*** 退款同步查询分页条数 ***/
    private Integer syncPaymentPageSize = 1000;
    /*** 退款同步查询次数 ***/
    private Integer syncPaymentLoopCount = 10;

    /**
     * 逾期时间
     */
    private Integer dueDate = 1;

    /**
     * 工单类型
     */
    private String orderType;

    /**
     * 工单唯一识别
     */
    private String processKey;

    /**
     * 补偿工单唯一识别
     */
    private String compensationProcessKey;
    /*** 退款同步订单号查询分页条数 ***/
    private Integer syncChannelPageSize = 200;

    /**
     * 补偿退款工单审批后，是否需要重校验的开关，open：开启重校验
     */
    private String reCheckCompensationRefund = Constants.CLOSE;

    /**
     * 批量上传最大订单数量
     */
    private Integer maxExcelSize = 1000;

    /**
     * 开关打开走payment,关闭走paymentcore
     */
    private boolean grayPay = false;

    /**
     * paymentcore灰度退款单号
     */
    private List<String> grayRefundNoList = Lists.newArrayList();

    private Map<String, String> refundScript = new HashMap<>();

    /**
     * 原路退回是否走bpm
     */
    private boolean isOrigRefundBpm = false;
    /**
     * 备份通道退回是否走bpm
     */
    private boolean isBackRefundBpm = true;

}
