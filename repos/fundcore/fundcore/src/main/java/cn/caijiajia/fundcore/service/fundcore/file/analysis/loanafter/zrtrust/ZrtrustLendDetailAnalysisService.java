package cn.caijiajia.fundcore.service.fundcore.file.analysis.loanafter.zrtrust;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CreditCustomerInfoBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExtendInfo;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderExtendInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.lend.detail.AbstractLendDetailAnalysisService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *  FileGenTypeEnum.LEND
 * @desc ：中融 放款明细文件
 * @auth ：mickey
 * @date ：2023/2/10
 **/
@Slf4j
@Service
@SupportBank(BankEnum.ZRTRUST)
public class ZrtrustLendDetailAnalysisService extends AbstractLendDetailAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private StageOrderExtendInfoService stageOrderExtendInfoService;
    @Autowired
    private Configs configs;

    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        List<StageOrder> stageOrders = stageOrderService.querySuccessStageOrder(executeDate);
        if (CollectionUtils.isEmpty(stageOrders)) {
            return null;
        }
        Map<String, String> fundAssetId = configs.getFundAssetId();

        String bizDate = convertDate(executeDate, ZrTrustConst.DATE_STYLE);
        String separator = ZrTrustConst.SEPARATOR;
        List<String> contentList = stageOrders.stream().map(order -> {
            CreditInfo creditInfo = creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                    .uid(order.getUid()).bank(order.getFund())
                    .assetId(order.getAssetId()).build());
            StageOrderExtendInfo extendInfo = stageOrderExtendInfoService.getByOrderNo(order.getStageOrderNo());
            CreditCustomerInfoBo creditCustomerInfoBo = JSONObject.toJavaObject(JSONObject.parseObject(extendInfo.getExtendInfo()), CreditCustomerInfoBo.class);
            StringBuilder sb = new StringBuilder();
            sb.append(bizDate).append(separator);
            // 借据编号
            sb.append(order.getLoanReceiptNo()).append(separator);
            // 合同编号
            sb.append(order.getLoanReceiptNo()).append(separator);
            // 项目编号
            sb.append(fundAssetId.get(order.getAssetId())).append(separator);
            // 授信额度编号
            sb.append(creditInfo.getRsv1()).append(separator);
            // 授信额度
            sb.append(creditInfo.getCreditLimit()).append(separator);
            // 客户编号
            sb.append("").append(separator);
            // 证件类型
            sb.append("10").append(separator);
            // 证件号码
            sb.append(creditCustomerInfoBo.getIdNo()).append(separator);
            // 收款银行卡行名
            sb.append(creditCustomerInfoBo.getBankName()).append(separator);
            // 收款银行卡卡号
            sb.append(creditCustomerInfoBo.getBankCard()).append(separator);
            // 币种 默认CNY
            sb.append("CNY").append(separator);
            // 业务申请地行政区划代码 空
            sb.append("").append(separator);
            // 贷款发放形式 默认1
            sb.append(1).append(separator);
            // 放款日期
            sb.append(bizDate).append(separator);
            // 放款金额
            sb.append(order.getAmount()).append(separator);
            // 到期日期
            sb.append(convertDate(DateUtils.addMonth(order.getBizDate(),order.getTotalStage()),ZrTrustConst.DATE_STYLE)).append(separator);
            // 本金还款频率 默认03
            sb.append("03").append(separator);
            // 利息还款频率 默认03
            sb.append("03").append(separator);
            // 利率类型 默认F
            sb.append("F").append(separator);
            // 还款期数
            sb.append(order.getTotalStage()).append(separator);
            // 还款方式 默认11
            sb.append("11").append(separator);
            // 贷款担保方式
            sb.append("4").append(separator);
            // 贷款业务大类 默认1
            sb.append("1").append(separator);
            // 贷款业务种类细分 默认 91
            sb.append("91").append(separator);
            // 借款IRR利率
            BigDecimal lendRate = order.getFundInterestRate().multiply(BigDecimal.valueOf(100)).setScale(0,BigDecimal.ROUND_HALF_UP);
            sb.append(lendRate.toPlainString()).append(separator);
            // 借款合同利率
            sb.append(lendRate.toPlainString()).append(separator);
            // 贷款用途
            sb.append(getUsage(creditCustomerInfoBo.getComUseType()));
            return sb.toString();
        }).filter(s -> StringUtils.isNotBlank(s)).collect(Collectors.toList());

        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(contentList).build();
        return Arrays.asList(JSONObject.toJSONString(singleAssembleResult));
    }

    private static String getUsage(String usage) {
        if (StringUtils.isBlank(usage) || "null".equalsIgnoreCase(usage)) {
            return "11";
        }
        switch (usage) {
            case "1":
                return "08";
            case "2":
                return "14";
            case "3":
                return "12";
            case "4":
                return "10";
            case "5":
                return "13";
            case "6":
                return "13";
            case "7":
                return "15";
            case "8":
                return "11";
            default:
                return "11";

        }
    }

    @Override
    public String analysis(String bank, String evidence) {
        return evidence;
    }
}
