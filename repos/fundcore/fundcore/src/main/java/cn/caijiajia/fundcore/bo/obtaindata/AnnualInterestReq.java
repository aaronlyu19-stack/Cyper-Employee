package cn.caijiajia.fundcore.bo.obtaindata;

import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 年利率查询请求参数
 *
 * @Author wangjingyuan
 * @Date 2019-05-10 14:33
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnnualInterestReq implements IBankAware {

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 资方
     */
    private String bank;

    /**
     * 资产代码
     */
    private String assetId;

    /**
     * 借款期数
     */
    private Integer stageTerm;

    /**
     * 产品代码
     */
    private String productId;

    /**
     * 借款金额
     */
    private Integer amount;

    /**
     * 借款业务流水号
     */
    private String bizSerial;
}
