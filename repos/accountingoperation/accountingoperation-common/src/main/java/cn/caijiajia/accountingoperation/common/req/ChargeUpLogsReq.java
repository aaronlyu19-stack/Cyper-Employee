package cn.caijiajia.accountingoperation.common.req;

import cn.caijiajia.accountingoperation.common.constants.chargeup.ChargeUpRequestSceneEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Date 2019/2/14
 * @Time 上午11:46
 * @Author LiLongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChargeUpLogsReq {
    /*
     * 转账开始日期
     * */
    private String transDateStart;

    /*
     * 转账结束日期
     * */
    private String transDateEnd;

    /*
     * 转账金额from
     * */
    private Integer transAmountFrom;

    /**
     * 转账金额to
     */
    private Integer transAmountTo;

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

    /**
     * 操作人uid
     */
    private String uid;

    /**
     * 请求场景
     */
    private ChargeUpRequestSceneEnum requestSceneEnum;


    /**
     * 备注
     */
    private String remark;

    private int pageIndex = 1;

    private int pageSize = 20;
}
