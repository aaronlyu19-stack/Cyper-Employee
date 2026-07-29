package cn.caijiajia.hbloandeal.service.repay.builder;

import cn.caijiajia.loanproduct.common.Resp.TransLogLendExtendResp;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @author Terry
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingRepayBuildParams {
    private String uid;
    private List<StagePlanDom> stagePlanDoms;
    private List<Map> accounts;
    private Map<String, TransLogLendExtendResp> loanDetailMap;
    private List<String> combineOrderList;
}