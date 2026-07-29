package cn.caijiajia.loancore.common.resp;

import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 还款解锁请求对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("还款解锁请求对象")
@Accessors(chain = true)
public class RepayClearResp extends BaseResp {


}
