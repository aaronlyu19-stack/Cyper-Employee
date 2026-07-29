package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.qinnobank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

/**
 * 数禾借款服务协议
 *
 * @author 胡彪
 * @date 2019-09-28
 */
@Slf4j
@Service
public class QinnobankWtdbhtEsignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private ResourceMappingTool resourceMappingTool;

    @Override
    public void param(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo, Map<String, Object> param) {
        LendForm lendForm = lendTransBo.getLendForm();
        CardVo creditCardVo = obtainCardService.getCardInfo(lendForm.getDebitCardNo());

        // 获取保单费用
//        Map<String, String> map = new HashMap<>();
//        map.put("orderNo", lendForm.getStageOrderNo());
//        map.put("uid", lendForm.getUid());
//        map.put("includePlan", "true");
//        StageOrdersResp loanOrdersInfo = loanOrdersInfoClient.getLoanOrdersInfo(map);
//        Integer warrantyFee = 0;
//        if (null != loanOrdersInfo
//                && CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList())
//                && loanOrdersInfo.getOrdersInfoList().get(0).getLendStatus().equals(StagePlanStatusEnum.LENDING.name())) {
//            warrantyFee = Optional.ofNullable(loanOrdersInfo.getOrdersInfoList().get(0).getOrderWarrantyFee()).orElse(0);
//        } else {
//            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, "保费获取失败");
//        }
        Integer  warrantyFee = resourceMappingTool.getWarrantyFeeNew(lendForm.getUid(),lendForm.getStageOrderNo());
        Date now = new Date();
        UserApplyInfoResp resp = obtainUserInfoService.getUserInfo(lendForm.getUid());
        param.put(ContractConstant.CONTRACT_NO_NEW, lendForm.getStageOrderNo());
        param.put(ContractConstant.USER_ID_NO, resp.getIdentificationNo());
        param.put(ContractConstant.USER_NAME, resp.getName());
        param.put(ContractConstant.USER_MOBILE, resp.getMobile());
        param.put("loanNo", "HB"+lendTransBo.getLendProcess().getApplyNo());
        param.put(ContractConstant.USER_EMAIL, resp.getEmail() == null ? "" : resp.getEmail());
        param.put(ContractConstant.PRINCIPLE, MoneyUtil.fen2Yuan(lendForm.getAmount()).toString());
        param.put(ContractConstant.STAGE, Integer.toString(lendForm.getTotalStage()));
        param.put(ContractConstant.SHUHE_FUWUFEI_ALL, new BigDecimal(warrantyFee).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP).toString());
        param.put(ContractConstant.REPAY_CARD_NO, lendForm.getDebitCardNo());
        param.put(ContractConstant.REPAY_CARD_NAME, creditCardVo == null ? "" : creditCardVo.getBankName());
        param.put(ContractConstant.CONTACT_ADDR, resp.getIdentAddress());
        param.put(ContractConstant.SIGN_DAY, DateUtils.dateToString(now, DateStyle.YYYY_MM_DD_CN));
        param.put(ContractConstant.CONTRACT_NO_NEW, "HB"+lendTransBo.getLendProcess().getApplyNo());
    }
}
