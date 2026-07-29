package cn.sunline.cls.base.service.api.datarecovery;

import lombok.Data;

/**
 * <pre>
 * 重新入账明细
 * </pre>
 *
 * @author wangtaotao
 * @date 2020/8/13
 */
@Data
public class LoanReIncomeDetail {

    /**
     * 用户id
     */
    private String uid;
    /**
     * 订单号
     */
    private String billNo;
    /**
     * 银行
     */
    private String bank;
}
