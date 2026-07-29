package cn.caijiajia.fundcore.bo.common;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 放款成功更新参数
 *
 * @Author wangjingyuan
 * @Date 2019-04-22 17:18
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
public class LendSuccessUpdateBo {

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 资方
     */
    private String bank;

    /**
     * 产品编号
     */
    private String assetId;

    /**
     * 借据号
     */
    private String loanNo;

    /**
     * 资方生成合同号，暂时不用
     */
    private String contractNo;

    /**
     * 放款金额
     */
    private Integer amount;
    /**
     * 放款金额
     */
    private Integer availLimtiAmt;
    /**
     * 存储放款申请时间
     */
    private Date merchDate;

}
