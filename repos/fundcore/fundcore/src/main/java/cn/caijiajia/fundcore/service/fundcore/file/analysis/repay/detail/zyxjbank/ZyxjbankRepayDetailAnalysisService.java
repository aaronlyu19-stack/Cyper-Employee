package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.zyxjbank;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_1;

/**
 * 中原分润还款明细
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.ZYXJBANK)
public class ZyxjbankRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Override
    public String analysis(String bank, String stagePlanInfo) {
        String[] orderAndStage = stagePlanInfo.split(SPLIT_SYMBOL_1);
        log.info("ZyxjbankRepayDetailAnalysisService中原分润5期还款明细:{}", stagePlanInfo);
        if (orderAndStage.length==0) {
            return null;
        }
        // 订单号
        String orderNo = orderAndStage[0];
        // 还款流水号
        String accountSeq = orderAndStage[1];
        // 还款期数
        int stageNo = Integer.parseInt(orderAndStage[2]);
        // 还款日期（应还）
        String psDueDt =orderAndStage[3];
        // 还款总额（应还）
        int lastestRepayAmt=Integer.parseInt(orderAndStage[4]);
        // 还款本金（应还）
        int psPrcpAmt=Integer.parseInt(orderAndStage[5]);
        // 是否部分还款
        String isPartialRepayment=orderAndStage[6];
        // 还款总额（实际）
        int actRepayAmt=Integer.parseInt(orderAndStage[7]);
        // 还款类型
        String paymMode = orderAndStage[8];
        // 还款状态
        String paySts = orderAndStage[9];
        // 还款日期（实还）
        String actDueDt =orderAndStage[10];
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        if (stageOrder == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单不存在:" + orderNo);
        }
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(stageOrder.getUid());
        JSONObject lendInfoJson = new JSONObject();
        lendInfoJson.put("cust_name", userInfo.getName());//姓名
        lendInfoJson.put("id_typ", "20");//证件类型
        lendInfoJson.put("id_no", userInfo.getIdentificationNo());//证件号码
        lendInfoJson.put("account_seq", accountSeq);//还款流水号
        lendInfoJson.put("loan_no", stageOrder.getLoanReceiptNo());//借据编号
        lendInfoJson.put("ps_perd_no", stageNo);//期数
        lendInfoJson.put("ps_due_dt", psDueDt);//还款日期
        lendInfoJson.put("lastest_repay_amt", MoneyUtil.fen2Yuan(lastestRepayAmt));
        lendInfoJson.put("ps_prcp_amt", MoneyUtil.fen2Yuan(psPrcpAmt));
        lendInfoJson.put("is_partial_repayment", isPartialRepayment);
        lendInfoJson.put("act_repay_amt", MoneyUtil.fen2Yuan(actRepayAmt));
        lendInfoJson.put("paym_mode", paymMode);
        lendInfoJson.put("pay_sts", paySts);
        lendInfoJson.put("act_due_dt", actDueDt);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("ps_prcp_amt",psPrcpAmt);
        jsonObject.put("act_repay_amt",actRepayAmt);
        jsonObject.put("analysis",lendInfoJson.toJSONString());

        log.info("ZyxjbankRepayDetailAnalysisService中原分润5期还款明细:{}", jsonObject.toJSONString());

        return jsonObject.toJSONString();
    }
}
