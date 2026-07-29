package cn.caijiajia.repayfront.common.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/6/21 08:04
 **/
@Data
@EqualsAndHashCode(callSuper = false)
@SuperBuilder
@AllArgsConstructor
public class RepayOrderConfResp extends RepaymentCheckResp {
}
