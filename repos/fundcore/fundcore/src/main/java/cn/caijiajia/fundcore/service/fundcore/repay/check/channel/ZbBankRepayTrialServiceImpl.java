package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;


@Slf4j
@Component(value = "zbBankRepayTrialService")
public class ZbBankRepayTrialServiceImpl implements IRepayTrialService {

    @Resource
    private StageOrderService stageOrderService;

    @Resource
    private CommonRepayTrialService commonRepayTrialService;

    @Resource
    private StagePlanService stagePlanService;
    @Resource
    private ObtainUserInfoService userInfoService;

    /**
     * 通过资方接口试算提前结清的还款金额
     *
     * @param stageOrderNo 还呗订单号
     */
    @Override
    public Integer getRepayTrial(String stageOrderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoEqualTo(stageOrderNo).andHbStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanService.selectByExample(example);
        Integer totalAmount = 0;
        if (CollectionUtils.isNotEmpty(stagePlans)){
            totalAmount = stagePlans.stream().mapToInt(StagePlan::getTotalAmount).sum();
        }

        //个人信息
        UserApplyInfoResp userInfo = userInfoService.getUserInfo(stageOrder.getUid());
        JSONObject data = new JSONObject();
        data.put("principalSum", totalAmount);
        data.put("userApplyInfoResp", userInfo);

        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .loanNo(stageOrder.getLoanReceiptNo())
                .orderNo(stageOrderNo)
                .settle(Boolean.TRUE)
                .dataJson(data)
                .uid(stageOrder.getUid()).build();
        log.info("资金方bank=[{}]还款试算入参repayTransBo=[{}]", stageOrder.getFund(), repayTransBo);

        RepayTrialResp repayTrialResp = commonRepayTrialService.repayTrialV2(repayTransBo);
        log.info("资金方bank=[{}]还款试算结果repayTrialResp=[{}]", stageOrder.getFund(), JSONObject.toJSONString(repayTrialResp));
        if (repayTrialResp != null && StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            return repayTrialResp.getTrialAmount().intValue();
        }
        return null;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.ZBBANK;
    }
}
