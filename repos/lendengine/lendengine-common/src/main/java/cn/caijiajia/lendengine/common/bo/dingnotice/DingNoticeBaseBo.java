package cn.caijiajia.lendengine.common.bo.dingnotice;

import cn.caijiajia.lendengine.common.constant.DataOperationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundconfig.schedule.bo
 * @BelongsProject: fundconfig
 * @Description：钉钉通知基本数据
 * @date 2023-10-27 16:49
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DingNoticeBaseBo {

    /**
     * 操作类型
     */
    private DataOperationType operationType;

    /**
     * 操作时间
     */
    private String operationTime;

    /**
     * 操作类目
     */
    private String operationItem;

    /**
     * 操作人
     */
    private String operator;

    private FundScheduleDingNoticeConfBo fundScheduleDingNoticeConfBo;

    public static String dingNoticeHeadText(DingNoticeBaseBo dingNoticeBaseBo) {
        return dingNoticeBaseBo.getOperator()
                + " "
                + dingNoticeBaseBo.getOperationTime()
                + " "
                + "<font color=\"#0000FF\">" + dingNoticeBaseBo.getOperationType().getDesc() + "</font>"
                + " "
                + dingNoticeBaseBo.operationItem;
    }
}
