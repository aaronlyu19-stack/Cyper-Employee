package cn.caijiajia.lendengine.common.bo.dingnotice;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundconfig.schedule.bo
 * @BelongsProject: fundconfig
 * @Description：钉钉变更通知信息Bo
 * @date 2023-10-27 16:46
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DingFundScheduleBasicConfigBo extends DingNoticeBaseBo {

    private String operationTitle;
    /**
     * 资金熔断管理变更后/资金延迟放款管理变更后
     */
    private LendFuseConfigNoticeBo afterLendFuseConfigNoticeBo;

    /**
     * 资金熔断管理变更前/资金延迟放款管理变更前
     */
    private LendFuseConfigNoticeBo beforeLendFuseConfigNoticeBo;
}
