package cn.caijiajia.channelcore.resp;

import cn.caijiajia.channelcore.vo.CreditLimitVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/12 19:23
 */
@Getter
@Setter
@ApiModel("额度查询申请响应对象")
public class LimitResultResponse extends BaseResp {

    @ApiModelProperty("小贷uid")
    private String uid;

    /**
     * 授信额度
     */
    private List<CreditLimitVO> creditLimitList;
}
