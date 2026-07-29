package cn.caijiajia.fundcore.service.fundcore.file.analysis.lend.detail.xztrust;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.lend.detail.AbstractLendDetailAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.CommonConstant.LEND_CARD_IS_REPAY_CARD;

/**
 * Created by huangshimin on 2020-12-23.
 */
@Service
@SupportBank(BankEnum.XZTRUSTV2)
public class XztrustLendFileAnalysisService extends AbstractLendDetailAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private Configs configs;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public String analysis(String bank, String evidence) {
        return null;
    }

    @Override
    public String analysis(String bank, String orderNo, Map<String, Object> ext) {
        StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
        // 根据assetId统计
        if (!order.getAssetId().equals(ext.get("assetId"))) {
            return null;
        }

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        CardVo cardInfo = obtainCardService.getCardInfo(order.getLendCardNo());

        String projNo = configs.getFundAssetId().get(order.getAssetId());

        StringBuilder builder = new StringBuilder();
        // loanReqNo 预审申请编号
        builder.append(order.getLoanReceiptNo()).append("|");
        // loanPactNo 贷款合同编号
        builder.append(order.getLoanReceiptNo()).append("|");
        // projNo 信托项目编号
        builder.append(projNo).append("|");
        // custName 客户名称
        builder.append(userInfo.getName()).append("|");
        // idType 证件类型
        builder.append("0|");
        // idNo 证件号码
        builder.append(userInfo.getIdentificationNo()).append("|");
        // dbBankName 放款银行名
        builder.append(cardInfo.getBankName()).append("|");
        // dbBankAccount 放款账户卡号
        builder.append(cardInfo.getCardNo()).append("|");
        // dbAccountName 放款账户名
        builder.append(userInfo.getName()).append("|");
        // pactAmt 贷款金额
        builder.append(MoneyUtil.fen2Yuan(order.getAmount())).append("|");
        // result 放款结果
        builder.append("1|");
        // loanDate 放款日期
        builder.append(DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD));

        // 推送南航资本
        if (configs.getBankAssetidList().containsKey(CommonConstant.XZTRUSTV2_NEED_UPLOAD_NHZZ)
                && configs.getBankAssetidList().get(CommonConstant.XZTRUSTV2_NEED_UPLOAD_NHZZ).contains(order.getAssetId())){
            builder.append("#");
            buildLendApplyFile(builder, order, userInfo, cardInfo, projNo);
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("totalAmt", order.getAmount());
        jsonObject.put("analysis", builder.toString());
        return jsonObject.toJSONString();
    }

    private void buildLendApplyFile(StringBuilder builder, StageOrder order, UserApplyInfoResp userInfo, CardVo cardInfo, String projNo) {
        StagePlan lastStage = stagePlanService.getStagePlanByStage(order.getStageOrderNo(), order.getTotalStage());
        LendProcessParam lendProcessParam = null;
        if (StringUtils.isNotBlank(order.getRespInfo())) {
            lendProcessParam = JSONObject.parseObject(order.getRespInfo(), LendProcessParam.class);
        }
        // 信托平台方
        builder.append("SHXZ").append("|");
        // 信托项目编号
        builder.append(projNo).append("|");
        // 信托计划期数
        builder.append(order.getAssetId().split("_")[1]).append("|");
        // 放款申请编号
        builder.append(order.getTransSerial()).append("|");
        // 借款合同号
        builder.append(order.getLoanReceiptNo()).append("|");
        // 客户号
        builder.append(order.getUid()).append("|");
        // 证件号码
        builder.append(userInfo.getIdentificationNo().replaceAll("(?<=\\w{4})\\w(?=\\w{4})", "*")).append("|");
        // 贷款金额
        builder.append(MoneyUtil.fen2Yuan(order.getAmount())).append("|");
        // 利率（月）
        builder.append(order.getGuaranteeFeePointcut().setScale(2, RoundingMode.HALF_UP)).append("|");
        // 贷款期数
        builder.append(order.getTotalStage()).append("|");
        // 申请地点
        builder.append("000000|");
        // 申请用途
        builder.append(lendProcessParam != null ? covertPurpose(lendProcessParam.getComUseType()) : "07").append("|");
        // 担保方式
        builder.append("4|");
        // 申请日期
        builder.append(DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD)).append("|");
        // 到期日期
        builder.append(DateUtils.dateToString(lastStage.getRepayDate(), DateStyle.YYYY_MM_DD)).append("|");
        // 还款方式
        builder.append("03").append("|");
        // 扣款日类型
        builder.append("01").append("|");
        // 扣款日期
        builder.append("|");
        // 放款订单时间
        builder.append(DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD_HH_MM_SS)).append("|");
        // 商户名称
        builder.append("|");
        // 订单号
        builder.append("|");
        // 借款状态
        builder.append("00");
    }

    /**
     * 借款用途映射
     *
     * @param comUseType 1：装修  2：婚庆  3：旅游  4：体育  5：租房  6：汽车周边  7：电子数码产品  8：医疗
     * @return
     */
    private String covertPurpose(String comUseType) {
        String loanUse = "07";
        if (StringUtils.isBlank(comUseType)) {
            return loanUse;
        }
        if ("1".equals(comUseType)) {
            loanUse = "03";
        }
        return loanUse;

    }
}
