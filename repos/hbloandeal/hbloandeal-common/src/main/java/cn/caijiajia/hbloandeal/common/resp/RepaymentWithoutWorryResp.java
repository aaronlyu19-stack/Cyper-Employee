package cn.caijiajia.hbloandeal.common.resp;

import cn.caijiajia.hbloandeal.common.constant.RepaymentWithoutWorryLendResultEnum;
import lombok.*;

/**
 * @ClassName RepaymentWithoutWorryResp
 * @Description 信用卡还款-还呗无忧的相应参数
 * @Author wangzhenbin
 * @Date 2019/1/14 6:32 PM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepaymentWithoutWorryResp {

    /**
     * 发起借款状态
     */
    private RepaymentWithoutWorryLendResultEnum repaymentWithoutWorryLendResultEnum;

    /** 借款结果信息 */
    private String message;

    /** 交易流水 */
    private String bizSerial;


}
