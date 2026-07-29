package cn.caijiajia.lendfacade.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendBlockInfo {

    /**
     * 风险阻断类型
     * PASS:通过，不阻断
     * RISK_BLOCK:风险阻断，需补资料
     * FORCE_BLOCK:强制阻断，不可继续流程
     * @see cn.caijiajia.riskbizcore.common.constant.RiskBizBlockType
     */
    private String riskBlockType;

    /**
     * 需要补充的资料类型
     * @see cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType
     * @see cn.caijiajia.lendfacade.common.constans.BusinessExecutionEnum
     */
    private List<ExecutionItem> executionItems;

    /**
     * 引起风险阻断的管制码
     */
    private List<String> blockCodeList;

    /**
     * 响应码，辅助前台选择提示话术
     */
    private String riskRespCode;

    /**
     * 扩展字段
     */
    private Map<String,Object> extendInfoMap;

    /**
     * 拦截原因，原因由借款发起vincio获得
     */
    private String reasonCode;

    /**
     * 强制补联系人数量
     */
    private Integer forceConcatNum;

    /**
     * 非强制补联系人数量
     */
    private Integer commonConcatNum;
}
