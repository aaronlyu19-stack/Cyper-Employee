package cn.caijiajia.channelcore.components.domain.limit;

import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.constants.enums.LimitAdjustBizSceneEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/14 10:31
 */
@Getter
@Setter
@NoArgsConstructor
public class LimitInfoBO extends BaseInfoBo {

    /**
     * 授信额度
     */
    private List<CreditLimitBO> creditLimitList;

    /**
     * 产品码
     */
    @ApiModelProperty("产品列表")
    private List<String> productList;
}
