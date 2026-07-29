package cn.caijiajia.accountingoperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2019/12/19 11:13
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class TagApplyConfirmReq {

    private String batchNo;

    private String applyComment;

    //是否同步docking 0不同步 1同步
    private int syncDocking;

    /*
     * 生效时间
     */
    private String effectiveTime;
    //资方批次号
    private String bankBatchNo;
    //资方回购总金额
    private int bankBuybackAmount;

    /**
     * 标签组明细类型，BUYBACK_ASSETS：回购标签组-资产标，BUYBACK_SETTLE：回购标签组-结算标
      */
    private String tagTypeDetail;

    /**
     * 是否打标0-不打标（无需提交后端），1-打标，2-无处理(前端未有特殊处理的)
     */
    private int markTag;

}
