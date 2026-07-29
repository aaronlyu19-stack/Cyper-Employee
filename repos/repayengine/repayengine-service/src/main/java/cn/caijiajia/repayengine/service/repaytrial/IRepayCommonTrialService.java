package cn.caijiajia.repayengine.service.repaytrial;

import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBoV3;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.bo.bill.ByStagePlanRepaymentBill;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
public interface IRepayCommonTrialService {

    RepayTrialV3Resp repayTrialV3(BaseRepaymentBill repaymentBill, RepayApplyBo repayApplyBo,String sceneCode);

    void saveTrialResultV3(RepayTrialBoV3 repayTrialBo) ;

    void saveTrialResult(BaseRepaymentBill repaymentBill, RepayTrialReq repayTrialReq, RepayTrialResp repayTrialResp, List<StageOrderWrapper> stageOrderWrapperList, RepayApplyBo repayApplyBo);

    void saveTrialResultV3(BaseRepaymentBill repaymentBill, RepayTrialV3Resp repayTrialV3Resp, List<StageOrderWrapper> stageOrderWrapperList, RepayApplyBo repayApplyBo);

    List<RepayTrialBill> selectByRepayApplyNo(String repayApplyNo);

    /**
     * 根据业务主键查询唯一的还款试算单，要求一定能获取到
     */
    RepayTrialBill safetyGetOneByTrialBillNo(String repaymentBillNo);


    /**
     * 根据业务主键查询唯一的还款试算单，要求一定能获取到
     */
    RepayTrialBill filterCurrRepatTrialBill(RepayTrialBill repayTrialBill,String repaymentBillNo);
}
