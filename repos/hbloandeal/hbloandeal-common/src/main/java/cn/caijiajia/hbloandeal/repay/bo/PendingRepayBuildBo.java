package cn.caijiajia.hbloandeal.repay.bo;

import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import cn.caijiajia.tradeorder.common.resp.view.PendingPlanQueryResp;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import cn.sunline.feignclient.model.tnt.stmt.StmtListFeign;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @program: hbloandeal
 * @description: 我的待还处理 bo
 * @author: chenxinxin
 * @create: 2020-07-22 11:15
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingRepayBuildBo {

    /**
     * uid
     */
    private String uid;

    /**
     * 用户授信状态
     */
    private String userStatus;

    /**
     * 待还类型
     */
    private String repaymentType;

    /**
     * 订单制待还订单-指定期限
     */
    private List<StagePlanDom> stagePlanDoms;

    /**
     * 订单制待还全订单
     */
    private List<StagePlanDom> totalStagePlanDoms;

    /**
     * DCP 待还账单
     */
    private TNTStmtQueryRespFeign dcpStmtQueryResp;

    /**
     * DCP 待还账单-指定期限
     */
    private List<StmtListFeign> dcpStmtList;

    /**
     * 待还信息
     */
    private PendingPlanQueryResp pendingPlanResp;

}
