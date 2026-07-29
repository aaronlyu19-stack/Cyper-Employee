package cn.caijiajia.lendengine.service.lend.v4.dto.output;

import cn.caijiajia.lendengine.common.bo.LightLendInfo;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.resp.LendengineBaseResp;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendMatch;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author limingliang
 */
@Data
public class LendMatchV2Output extends LendengineBaseResp {


    private String lendType;

    private Integer minLend;

    private Integer maxLend;

    private List<RepayTypeBoV3> repayTypeList;

    private LendRiskBlockOutputForLendMatch lendRiskBlockOutput;

    private LightLendInfo lightLendInfo;

    @ApiModelProperty(value = "可用额度金额上限")
    private Integer availableMaxLend;

}
