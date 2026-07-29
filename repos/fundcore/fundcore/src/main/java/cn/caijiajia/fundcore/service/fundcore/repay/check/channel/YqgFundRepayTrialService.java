package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.annotation.Resource;

/**
 * 洋钱罐提前结清时的还款试算
 *
 * @author wangyue
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.YQGFUND, supportBanks = {BankEnum.SGFQ,BankEnum.ORANGEFUND})
public class YqgFundRepayTrialService implements IRepayTrialService {

    @Resource
    private StageOrderService stageOrderService;
    
    @Resource
    private StagePlanService stagePlanService;

    @Resource
    private CreditInfoService creditInfoService;

    @Resource
    private CommonRepayTrialService commonRepayTrialService;

    /**
     * 通过资方接口试算提前结清的还款金额
     *
     * @param stageOrderNo 还呗订单号
     */
    @Override
    public Integer getRepayTrial(String stageOrderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(stageOrderNo);
        List<StagePlan> stagePlans = stagePlanService.listStagePlanByStageNoAsc(stageOrderNo);
        int totalStage = stagePlans.get(0).getTotalStage();
        StagePlan lastStage = stagePlanService.getStagePlan(stageOrderNo, totalStage);
        StagePlan lastSuccessStage = stagePlanService.getStagePlan(stageOrderNo, totalStage-1);
        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        String memberId = creditInfo.getCertNo();
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.CREDIT_INFO,creditInfo);
        dataJson.put(GwParamKeyConstant.STAGE_ORDER,stageOrder);
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .loanNo(stageOrder.getLoanReceiptNo())//资方订单号
                .orderNo(stageOrderNo)//还呗订单号
                .bankAccountNo(memberId)//相当于资方uid
                .settle(true)
                .uid(stageOrder.getUid())
                .dataJson(dataJson).build();//授信信息
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		try {
			Date date1 = sdf.parse(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
		    Date date2 = lastStage.getRepayDate();
			if(StagePlanStatusEnum.PAY_OFF.name().equals(lastSuccessStage.getFundStatus()) && !StagePlanStatusEnum.PAY_OFF.name().equals(lastStage.getFundStatus()) && date1.compareTo(date2) == 0) {
                dataJson.put("lightRepayDateRepay", Boolean.TRUE);
				repayTransBo.setSettle(false);
				repayTransBo.setStageNoList(Arrays.asList(totalStage));
		        }
		} catch (ParseException e) {
			log.warn("资金方还款试算日期转化异常bank=[{}],repayTransBo=[{}]", stageOrder.getFund(), repayTransBo);
		}  
        log.info("资金方还款试算入参bank=[{}],repayTransBo=[{}]", stageOrder.getFund(), repayTransBo);
        RepayTrialResp repayTrialResp = commonRepayTrialService.repayTrialV2(repayTransBo);
        log.info("资金方还款试算结果bank=[{}],repayTrialResp=[{}]", stageOrder.getFund(), JSON.toJSONString(repayTrialResp));
        if (repayTrialResp != null && StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            return repayTrialResp.getTrialAmount().intValue();
        }
        return null;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.YQGFUND;
    }
}
