package cn.caijiajia.fundcore.service.fundcore.file.analysis.lend.detail.zyxjbank;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.lend.detail.AbstractLendDetailAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 中原分润借款明细
 */
@Slf4j
@Service
@SupportBank(BankEnum.ZYXJBANK)
public class ZyxjBankLendFileAnalysisService extends AbstractLendDetailAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private Configs configs;
    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    public String analysis(String bank, String orderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
        if (stageOrder == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单不存在:" + orderNo);
        }
//        String contNo = "";//合同编号
//        String respInfo = stageOrder.getRespInfo();
//        if (StringUtils.isNotBlank(respInfo)) {
//            LendProcessParam lendParam = JSONObject.parseObject(respInfo, LendProcessParam.class);
//            if (StringUtils.isNotBlank(lendParam.getLoanBizNo())) {
//                contNo = lendParam.getLoanBizNo();
//            }
//        }
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(stageOrder.getUid());
        CardVo cardInfo = obtainCardService.getCardInfo(stageOrder.getLendCardNo());
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        JSONObject lendInfoJson = new JSONObject();
        lendInfoJson.put("cust_name", userInfo.getName());//姓名
        lendInfoJson.put("id_typ", "20");//证件类型
        lendInfoJson.put("id_no", userInfo.getIdentificationNo());//证件号码
        lendInfoJson.put("cont_no", creditInfo.getCreditNo());//合同编号
        lendInfoJson.put("loan_no", stageOrder.getLoanReceiptNo());//借据编号
        lendInfoJson.put("cooppf_appl_cde", stageOrder.getBizSerial());//发起方业务流水号
        lendInfoJson.put("trade_typ", "01");//交易类型
        lendInfoJson.put("real_down_amt", MoneyUtil.fen2Yuan(stageOrder.getAmount()));//交易金额
        lendInfoJson.put("rpym_ac_no", cardInfo.getCardNo());//银行卡号
        lendInfoJson.put("dn_sts", "01");//提款状态
        lendInfoJson.put("loan_actv_dt", DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYY_MM_DD.getValue()));//借据起息日
        lendInfoJson.put("loan_typ", configs.getBankProperties().get(bank).get("loanType").toString());//产品编码
        return lendInfoJson.toJSONString();
    }
}
