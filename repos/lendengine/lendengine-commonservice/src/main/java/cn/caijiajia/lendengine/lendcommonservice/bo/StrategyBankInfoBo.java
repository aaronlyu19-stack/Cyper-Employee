package cn.caijiajia.lendengine.lendcommonservice.bo;

import cn.caijiajia.lendengine.lendcommonservice.service.configcommon.constants.HoldActionTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author handian
 * @Date 2022/8/19 17:37
 * @Description:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StrategyBankInfoBo {
    /**
     * bank
     */
    private String bank;
    /**
     *
     */
    private String assetid;
    /**
     * @see HoldActionTypeEnum
     */
    private String holdAction;
}
