package cn.caijiajia.repayfront.common.req;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

/**
 * 还款置灰请求
 *
 * @author baizhaojun
 */
@Data
@SuperBuilder
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(description = "还款置灰请求")
public class RepayOrderGrayReq extends RepaymentCheckReq {

}
