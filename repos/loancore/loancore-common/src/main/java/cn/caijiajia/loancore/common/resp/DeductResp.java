package cn.caijiajia.loancore.common.resp;

import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 扣款记账结果
 */
@Getter
@Setter
@ApiModel("扣款记账结果")
@Accessors(chain = true)
public class DeductResp extends BaseResp {

}
