package cn.caijiajia.fundcore.bo.reconv2;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.SubLoanReceipt;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.enums.ReconFileType;
import cn.caijiajia.fundrecon.enums.ReconForceScene;
import com.alibaba.fastjson.JSONObject;
import lombok.*;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FundCoreRepayReconContext {

    private String bank;

    private String assetId;

    private ReconFileType reconType;

    private ReconForceScene forceScene;

    /**
     * 分布式锁KEY
     */
    private String lockKey;

    private boolean skipUpdateData;

    /**
     * 订单表
     */
    private StageOrder stageOrder;

    /**
     * 交易表
     */
    private TransLog transLog;

    /**
     * 原始还款计划
     */
    private Map<Integer, RepayPlanItemBo> origRepayPlanMap = new HashMap<>();

    /**
     * 需要变更的还款计划
     */
    private List<RepayPlanItemBo> changeRepayPlanList = new ArrayList<>();

    /**
     * left 回退还款计划
     * right 累加后最终的还款计划
     */
    private Pair<List<RepayPlanItemBo>, RepayPlanItemBo> back2Accum;


    /**
     * 相同交易流水号的 对账行数据
     */
    private List<RepayReconBo> reconBoByTransNos;


    private RepayReconBo reconBo;


    private JSONObject extraObj;


    private String subFund;

    /**
     * 联合贷子订单
     */
    private SubLoanReceipt subLoanReceipt;

    /**
     * 子借据原始还款计划
     */
    private Map<Integer, SubRepayPlanItemBo> origSubRepayPlanMap = new HashMap<>();

    /**
     * 子借据需要变更的还款计划
     */
    private List<SubRepayPlanItemBo> changeSubRepayPlanList = new ArrayList<>();
}
