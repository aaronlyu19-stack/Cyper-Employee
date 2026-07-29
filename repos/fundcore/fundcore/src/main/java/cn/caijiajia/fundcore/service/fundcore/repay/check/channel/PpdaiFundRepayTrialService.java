package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 拍拍贷金融提前结清时的还款试算
 *
 * @author wangyue
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.PPDAIFUND, supportBanks = {BankEnum.WXQZC, BankEnum.HBXJBANK, BankEnum.DUXIAOMAN, BankEnum.JDGOLDBAR, BankEnum.CREDITFLY, BankEnum.JRFUND, BankEnum.HRBANK,
        BankEnum.XYFUND, BankEnum.XYFUNDV2})
public class PpdaiFundRepayTrialService implements IRepayTrialService {

    @Resource
    private StageOrderService stageOrderService;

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
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        String memberId = creditInfo.getCertNo();
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.CREDIT_INFO, creditInfo);
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .loanNo(stageOrder.getLoanReceiptNo())//资方订单号
                .orderNo(stageOrderNo)//还呗订单号
                .bankAccountNo(memberId)//相当于资方uid
                .settle(true)
                .uid(stageOrder.getUid())
                .dataJson(dataJson).build();//授信信息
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
        return BankEnum.PPDAIFUND;
    }
}
