package cn.caijiajia.fundcore.service.fundcore.file.analysis.loanafter.customer.cebtrust;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.loanafter.customer.AbstractCustInfoAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 客户信息解析
 *
 * @Author wangjingyuan
 * @Date 2019-06-14 14:47
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.CEBTRUST)
public class CebTrustCustInfoAnalysisService extends AbstractCustInfoAnalysisService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    /**
     * 获取对应的内容
     *
     * @param bank 资方名称
     * @param uid
     * @return
     */
    @Override
    public String analysis(String bank, String uid) {
        UserApplyInfoResp user = obtainUserInfoService.getUserInfo(uid);

        StringBuilder sb = new StringBuilder();
        // 姓名
        sb.append(user.getName()).append(",");
        // 证件类型
        sb.append("1").append(",");
        //证件号码
        sb.append(user.getIdentificationNo()).append(",");
        // 性别
        sb.append("男".equals(user.getSex()) ? 1 : 2).append(",");
        // 证件签发日期 格式：YYYYMMdd
        sb.append(formatDate(user.getCardValidDateBegin())).append(",");
        // 证件到期日期 格式：YYYYMMdd
        sb.append(formatDate(user.getCardValidDateEnd())).append(",");
        // 国籍 CHN-中国 遵照
        sb.append("CHN").append(",");
        // 发证机关
        sb.append(user.getIssueGroup()).append(",");
        // 出生日期，格式：YYYYMMdd
        sb.append(user.getIdentificationNo().substring(6, 14)).append(",");
        // 最高学历 10-研究生,20-大学本科（简称“大学”）,30-大学专科和专科学校U（简称“大专”）,40-中等专业学校或中等技术学校,50-技术学校,60-高中,70-初中,80-小学,90-文盲或半文盲,99-未知。
        sb.append(getEduExpCode(user.getAcademic())).append(",");
        // 手机号码
        sb.append(user.getMobile()).append(",");
        // 电子邮箱
        sb.append(user.getEmail()).append(",");
        // 通讯地址
        sb.append(user.getAddress()).append(",");
        // 单位名称
        sb.append(replaceSymbol(user.getCompanyName())).append(",");
        // 年收入(单位分)
        sb.append("").append(",");
        // 居住地址
        sb.append(replaceSymbol(user.getAddress())).append(",");
        // 婚姻状况 10 - 未婚,20 - 已婚,21 - 初婚,22 - 再婚,23 - 复婚, 30 - 丧偶,40 - 离婚,90 - 未说明的婚姻状况。
        sb.append(convertMarriage(user.getMarriage()));
        return sb.toString();
    }

    private static String getEduExpCode(String edu) {
        String code;
        switch (edu) {
            case "硕士":
            case "博士":
                code = "10";
                break;
            case "本科":
                code = "20";
                break;
            case "大专":
                code = "30";
                break;
            case "高中及中专":
                code = "40";
                break;
            case "高中":
                code = "60";
                break;
            case "高中以下":
            case "初中":
                code = "70";
                break;
            case "小学":
                code = "80";
                break;
            default:
                code = "99";
                break;
        }
        return code;
    }

    private String convertMarriage(String marriage) {
        if (Strings.isNullOrEmpty(marriage)) {
            return "90";
        }
        String afterConvert;
        switch (marriage) {
            case "未婚":
                afterConvert = "10";
                break;
            case "已婚":
                afterConvert = "20";
                break;
            case "初婚":
                afterConvert = "21";
                break;
            case "再婚":
                afterConvert = "22";
                break;
            case "复婚":
                afterConvert = "23";
                break;
            case "丧偶":
                afterConvert = "30";
                break;
            case "离婚":
                afterConvert = "40";
                break;
            default:
                afterConvert = "90";
        }
        return afterConvert;
    }

    private String formatDate(String dt) {
        try {
            if (Strings.isNullOrEmpty(dt)) {
                return null;
            }
            Date tmpDt = DateUtils.stringToDate(dt, DateStyle.YYYY_MM_DD1);
            return DateUtils.dateToString(tmpDt, DateStyle.YYYYMMDD);
        } catch (Exception e) {
            return null;
        }
    }

    private String replaceSymbol(String origin) {
        if (Strings.isNullOrEmpty(origin)) {
            return null;
        }
        return origin.replace(",", "");
    }
}
