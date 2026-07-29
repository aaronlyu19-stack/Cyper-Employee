package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.srcbank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.DefaultBlankEsignService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

/**
 * 个人贷款委托担保合同
 *
 * @author 胡彪
 * @date 2019-09-28
 */
@Slf4j
@Service
public class SrcbankDbhtEsignService extends DefaultBlankEsignService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private ResourceMappingTool resourceMappingTool;

    @Override
    protected Map<String, Object> buildEsignParam(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        UserApplyInfoResp resp = obtainUserInfoService.getUserInfo(lendForm.getUid());
        CardVo creditCardVo = obtainCardService.getCardInfo(lendForm.getDebitCardNo());

        // 获取保单费用
        Integer warrantyFee = getWarrantyFee(lendForm);

        Map<String, Object> params = Maps.newHashMap();
        params.put("contractNoNew",lendTransBo.getLendProcess().getLendResult().getContractNo());
        params.put("userName", resp.getName());
        params.put("userIdNo", resp.getIdentificationNo());
        params.put("userMobile", resp.getMobile());
        params.put("principle", MoneyUtil.fen2Yuan(lendForm.getAmount()).toString());
        params.put("stage", Integer.toString(lendForm.getTotalStage()));
        params.put("userEmail", Strings.isNullOrEmpty(resp.getEmail()) ? "" : resp.getEmail());
        params.put("shuhefuwufeiall", new BigDecimal(warrantyFee).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP).toString());
        params.put("repayCardName", creditCardVo == null ? "" : creditCardVo.getBankName());
        params.put("signDay", DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_CN));
        params.put("repayCardNo", lendForm.getDebitCardNo());
        params.put("contactAddr", resp.getIdentAddress());
        return params;
    }

    private Integer getWarrantyFee(LendForm lendForm) {
        if(commonConfigs.getTmpLoanWarrantyFee().containsKey(lendForm.getStageOrderNo())) {
            return Integer.parseInt(commonConfigs.getTmpLoanWarrantyFee().get(lendForm.getStageOrderNo()));
        }
        // 获取保单费用
//        Map<String, String> map = new HashMap<>();
//        map.put("orderNo", lendForm.getStageOrderNo());
//        map.put("uid", lendForm.getUid());
//        map.put("includePlan", "true");
//        Integer warrantyFee = 0;
//        StageOrdersResp loanOrdersInfo = loanOrdersInfoClient.getLoanOrdersInfo(map);
//        if (null != loanOrdersInfo
//                && CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList())
//                && loanOrdersInfo.getOrdersInfoList().get(0).getLendStatus().equals(StagePlanStatusEnum.LENDING.name())) {
//            warrantyFee = Optional.ofNullable(loanOrdersInfo.getOrdersInfoList().get(0).getOrderWarrantyFee()).orElse(0);
//        } else {
//            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, "保费获取失败");
//        }
//        return warrantyFee;
        return resourceMappingTool.getWarrantyFeeNew(lendForm.getUid(),lendForm.getStageOrderNo());
    }

}
