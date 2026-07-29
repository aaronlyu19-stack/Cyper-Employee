package cn.caijiajia.repayengine.common.msg;

import lombok.*;

/**
 * @description: payment扣款结果消息
 * @author: wuqingwu
 * @create: 2022/06/15 17:38
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentDeductResultMsg {

    private String uid;
    private String bizSerial;//payment的bizSerial就是re的deductBillNo
    private String result;
}
