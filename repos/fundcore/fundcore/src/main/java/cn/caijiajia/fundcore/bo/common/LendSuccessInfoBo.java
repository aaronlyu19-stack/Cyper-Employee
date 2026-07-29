package cn.caijiajia.fundcore.bo.common;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 放款成功信息类
 *
 * @Author wangjingyuan
 * @Date 2019-04-18 20:18
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
public class LendSuccessInfoBo {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 放款申请流水号-与资方交互时
     */
    private String applyNo;

    /**
     * 借据号
     */
    private String loanNo;
}
