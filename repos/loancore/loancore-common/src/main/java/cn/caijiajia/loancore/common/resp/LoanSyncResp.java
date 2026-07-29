package cn.caijiajia.loancore.common.resp;

import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 账务同步响应对象
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
@ApiModel("账务同步响应")
@Accessors(chain = true)
public class LoanSyncResp extends BaseResp{
}
