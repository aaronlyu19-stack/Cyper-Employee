package cn.caijiajia.fundcore.service.fundcore.file.analysis.loanafter.zrtrust;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.loanafter.creditlimit.AbstractCreditLimitAnalysisService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @desc ：中融 授信额度信息文件  FileGenTypeEnum.CREDITLIMIT
 * @auth ：mickey
 * @date ：2023/2/10
 **/
@Slf4j
@Service
@SupportBank(BankEnum.ZRTRUST)
public class ZrtrustCreditLimitAnalysisService extends AbstractCreditLimitAnalysisService {

    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        List<CreditInfo> creditInfos = creditInfoService.queryByCreditAt(executeDate);
        if (CollectionUtils.isEmpty(creditInfos)) {
            return null;
        }
        String bizDate = convertDate(executeDate, ZrTrustConst.DATE_STYLE);
        String separator = ZrTrustConst.SEPARATOR;
        List<String> contentList = creditInfos.stream().map(creditInfo -> {
            StringBuilder sb = new StringBuilder();
            sb.append(bizDate).append(separator);
            // 客户编号
            sb.append("").append(separator);
            sb.append(creditInfo.getRsv1()).append(separator);
            sb.append("10").append(separator);
            sb.append(creditInfo.getCreditLimit()).append(separator);
            sb.append(convertDate(creditInfo.getCreditAt(),ZrTrustConst.DATE_STYLE)).append(separator);
            sb.append(creditInfo.getRsv2().replaceAll("-","/")).append(separator);
            sb.append("1").append(separator);
            sb.append(creditInfo.getCreditLimit()).append(separator);
            sb.append(creditInfo.getRsv1());
            return sb.toString();
        }).filter(s -> StringUtils.isNotBlank(s)).collect(Collectors.toList());

        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(contentList).build();
        return Arrays.asList(JSONObject.toJSONString(singleAssembleResult));
    }

    @Override
    public String analysis(String bank, String evidence) {
        return evidence;
    }
}
