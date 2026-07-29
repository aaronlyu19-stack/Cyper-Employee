package cn.caijiajia.accountingoperation.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Date 2019/2/14
 * @Time 上午11:57
 * @Author LiLongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class ChargeUpInfoBo {
    /*
     * 转账日期
     * */
    private String transDate;

    /*
     * 转账时间
     * */
    private String transTime;

    /*
     * 转账金额
     * */
    private Integer transAmount;

    /*
     * 摘要
     * */
    private String abstr;

    /*
     * 银行流水号
     * */
    private String bankSerial;
    /*
     * 付方名称
     * */
    private String paymentName;

    /*
     * 付方账号
     * */
    private String paymentAccount;

    /*
     * 还款渠道
     * */
    private String channel;

    /*
     * 对公账户(channel转换过来的)
     * */
    private String collectionAmount;

    /*
     * 溢缴款金额
     * */
    private Integer overFlowAmount;

    /*
     * 是否可选(置灰)
     * */
    private Boolean changeGrayFlag;

    /*
     * 是否部分还款
     * */
    private String repaymentStyle;
    /*
     * 缴款类型
     * */
    private String paymentType;

    private String remark;

    /**
     * 是否他人代还
     */
    private Boolean selfPay;

    /**
     * 状态
     */
    private String status;

    /**
     * 状态
     */
    private String matchRemark;

}
