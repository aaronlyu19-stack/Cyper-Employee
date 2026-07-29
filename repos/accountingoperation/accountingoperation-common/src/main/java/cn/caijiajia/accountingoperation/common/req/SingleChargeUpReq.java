package cn.caijiajia.accountingoperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @Date 2019/2/14
 * @Time 上午11:30
 * @Author LiLongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SingleChargeUpReq {
    /*
     * 转账日期
     * */
    @NotBlank
    private String transDate;

    /*
     * 转账时间
     * */
    private String transTime;

    /*
     * 转账金额
     * */
    @NotNull
    @DecimalMin(value = "0", message = "请正确输入转账金额")
    private Integer transAmount;

    /*
     * 摘要
     * */
    private String abstr;

    /*
     * 银行流水号
     * */
    @NotBlank
    private String bankSerial;

    /*
     * 付方名称
     * */
    private String paymentName;

    /*
     * 付方账号
     * */
    @NotBlank
    private String paymentAccount;

    /*
     * 还款渠道
     * */
    @NotBlank
    private String channel;

}
