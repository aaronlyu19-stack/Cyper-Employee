package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.LightLendInfo;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author limingliang
 */
@Data
@ApiModel("借款方案获取V2响应")
public class LendMatchV2Resp extends LendengineBaseResp implements ILogExtend {

    /**
     * 借款类型
     * 预借款或正式借款「LOAN、LIGHT_PRELOAN」
     */
    @ApiModelProperty(value = "借款类型，LOAN:正式借款；PRELOAN：重资产预借款（目前不会返回）;LIGHT_PRELOAN:轻资产预借款")
    private String lendType="LOAN";

    @ApiModelProperty(value = "金额下限")
    private Integer minLend;

    @ApiModelProperty(value = "金额上限")
    private Integer maxLend;

    @ApiModelProperty(value = "可用额度金额上限")
    private Integer availableMaxLend;

    @ApiModelProperty(value = "还款方式")
    private List<RepayTypeBoV3> repayTypeList;

    @ApiModelProperty("借款风险阻断响应")
    private LendRiskBlockRespForLendMatch lendRiskBlockResp;

    @ApiModelProperty("轻资产借款信息")
    private LightLendInfo lightLendInfo;

    @ApiModel("借款风险阻断响应「LendMatch」")
    @Data
    public static class LendRiskBlockRespForLendMatch extends LendRiskBlockCommonResp {

        /**
         * 管制码禁申天数
         */
        @ApiModelProperty(value = "管制码禁申天数", required = false)
        private Integer rbDays;

        /**
         * 管制码已禁天数
         */
        @ApiModelProperty(value = "管制码已禁天数", required = false)
        private Integer rbEdDays;

        /**
         * 禁申解除日期
         */
        @ApiModelProperty(value = "管制码禁申解除日期", required = false)
        private String rbDeregulationDate;
    }

    @Override
    public Map<String, Object> logExtend() {
         Map<String, Object> map= Maps.newHashMap();
         map.put("lendType",lendType);
        return map;
    }
}
