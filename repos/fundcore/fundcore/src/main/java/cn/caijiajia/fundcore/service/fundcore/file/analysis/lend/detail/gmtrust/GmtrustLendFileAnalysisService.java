package cn.caijiajia.fundcore.service.fundcore.file.analysis.lend.detail.gmtrust;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.lend.detail.AbstractLendDetailAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 国民放款清单文件
 * @Date : 2022/8/15
 */
@Service
@SupportBank(BankEnum.GMTRUST)
public class GmtrustLendFileAnalysisService extends AbstractLendDetailAnalysisService {
    private List<String> assetList= Arrays.asList("GMTRUST_ZSPH");

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private Configs configs;


    @Override
    public String analysis(String bank, String evidence) {
        return null;
    }

    @Override
    public String analysis(String bank, String orderNo, Map<String, Object> ext) {
         StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        // 根据assetId统计
        if (!order.getAssetId().equals(ext.get("assetId")) && !assetList.contains(order.getAssetId())) {
            return null;
        }
        //当传非 GMTRUST_ZSPH 或 GMTRUST_ZSPH_1时, order传GMTRUST_ZSPH 或 GMTRUST_ZSPH_1的数据会解析，所以排除该情况
        if(!assetList.contains(ext.get("assetId")) && assetList.contains(order.getAssetId())){
            return null;
        }
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        CardVo cardInfo = obtainCardService.getCardInfo(order.getLendCardNo());

        StringBuilder builder = new StringBuilder();
        // loanReqNo 预审申请编号
        builder.append(order.getLoanReceiptNo()).append("|");
        // loanPactNo 贷款合同编号
        builder.append(order.getLoanReceiptNo()).append("|");
        // projNo 信托项目编号
        builder.append(configs.getFundAssetId().get(order.getAssetId())).append("|");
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
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("totalAmt", order.getAmount());
        jsonObject.put("analysis", builder.toString());
        return jsonObject.toJSONString();
    }
}