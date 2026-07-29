package cn.caijiajia.fundcore.service.fundcore.file.analysis.loanafter.zrtrust;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CreditCustomerInfoBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.loanafter.customer.AbstractCustInfoAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 *  @desc  ：FileGenTypeEnum.CUSTINFO
 *  @auth  ：mickey 
 *  @date  ：2023/2/13
 **/
@Slf4j
@Service
@SupportBank(BankEnum.ZRTRUST)
public class ZrtrustCustInfoAnalysisService extends AbstractCustInfoAnalysisService {

    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        List<CreditInfoWithBLOBs> creditInfoWithBLOBs = creditInfoService.queryBlobsByCreditAt(executeDate);
        if (CollectionUtils.isEmpty(creditInfoWithBLOBs)) {
            return null;
        }
        String bizDate = convertDate(executeDate, ZrTrustConst.DATE_STYLE);
        String separator = ZrTrustConst.SEPARATOR;

        List<String> contentList = creditInfoWithBLOBs.stream().map(bo -> {
            String requestInfo = bo.getRequestInfo();
            if (StringUtils.isBlank(requestInfo)) {
                log.warn("获取不到请求信息,{}", JSONObject.toJSONString(bo));
                return null;
            }
            CreditCustomerInfoBo creditCustomerInfoBo = JSONObject.toJavaObject(JSONObject.parseObject(requestInfo), CreditCustomerInfoBo.class);

            StringBuilder builder = new StringBuilder();
            // 业务日期
            builder.append(bizDate).append(separator);
            // 客户编号
            builder.append("").append(separator);
            // 客户姓名
            builder.append(creditCustomerInfoBo.getName()).append(separator);
            // 客户资料类型 默认11
            builder.append("11").append(separator);
            // 性别
            builder.append(getGender(creditCustomerInfoBo.getSex())).append(separator);
            // 出生日期
            builder.append(DateUtils.stringToString(creditCustomerInfoBo.getIdNo().substring(6, 14), DateStyle.YYYYMMDD, ZrTrustConst.DATE_STYLE)).append(separator);
            // 国籍 默认156
            builder.append("156").append(separator);
            // 证件类型 默认10
            builder.append("10").append(separator);
            // 证件号码
            builder.append(creditCustomerInfoBo.getIdNo()).append(separator);
            // 手机号码
            builder.append(creditCustomerInfoBo.getMobile()).append(separator);
            // 通讯地址 如果没有可填充身份证户籍地址
            builder.append(Optional.ofNullable(creditCustomerInfoBo.getAddress()).orElse(creditCustomerInfoBo.getIdAddress())).append(separator);
            // 通讯地址邮编
            builder.append("").append(separator);
            // 通讯地址行政区划 如北京市朝阳区为:110105
            builder.append("").append(separator);
            // 收款银行卡行名
            builder.append(creditCustomerInfoBo.getBankName()).append(separator);
            // 绑定银行卡号
            builder.append(creditCustomerInfoBo.getBankCard()).append(separator);
            // 电子邮编
            builder.append("").append(separator);
            // 户籍地址
            builder.append(creditCustomerInfoBo.getIdAddress()).append(separator);
            // 户籍所在地行政区划
            builder.append("").append(separator);
            // 居住状况
            builder.append("").append(separator);
            // 居住地详细地址
            builder.append("").append(separator);
            // 居住地邮编
            builder.append("").append(separator);
            // 居住地行政区划
            builder.append("").append(separator);
            // 住宅电话
            builder.append("").append(separator);
            // 学历
            builder.append(getEducation(creditCustomerInfoBo.getEducation())).append(separator);
            // 学位
            builder.append("").append(separator);
            // 就业状况
            builder.append("99").append(separator);
            // 就业状况是未知时，单位相关其他属性可为空
            // start
            // 单位名称
            builder.append("").append(separator);
            // 单位性质
            builder.append("").append(separator);
            // 单位所属行业
            builder.append("").append(separator);
            // 单位详细地址
            builder.append("").append(separator);
            // 单位所在地邮编
            builder.append("").append(separator);
            // 单位所在地行政区划
            builder.append("").append(separator);
            // 单位电话
            builder.append("").append(separator);
            // 职业
            builder.append("").append(separator);
            // 职务
            builder.append("").append(separator);
            // 职称
            builder.append("").append(separator);
            // end
            // 婚姻状况
            builder.append("").append(separator);
            // 配偶姓名
            builder.append("").append(separator);
            // 配偶证件类型
            builder.append("").append(separator);
            // 配偶证件号码
            builder.append("").append(separator);
            // 配偶联系电话
            builder.append("").append(separator);
            // 配偶工作单位
            builder.append("");

            return builder.toString();
        }).filter(s -> StringUtils.isNotBlank(s)).collect(Collectors.toList());
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(contentList).build();
        return Arrays.asList(JSONObject.toJSONString(singleAssembleResult));
    }

    static String getEducation(String edu) {
        switch (edu) {
            case "小学":
                return "80";
            case "初中":
                return "70";
            case "高中":
                return "60";
            case "大专":
                return "30";
            case "本科":
                return "20";
            case "硕士":
                return "10";
            case "博士":
                return "10";
            default:
                return "99";
        }
    }

    @Override
    public String analysis(String bank, String evidence) {
        return evidence;
    }

    private String getGender(String gender) {
        switch (gender) {
            case "女":
                return "3";
            case "男":
                return "2";
            default:
                return "1";
        }
    }


}
