package cn.caijiajia.customercenter.migration.synservice;

import cn.caijiajia.customercenter.base.enums.AcademicEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * apply_info表中 third_apply_info 数据解析
 *
 * @author 付晓飞
 * @date 2024/8/7 下午1:57
 */
public class UserApplyInfoParse {

    /**
     * 学历
     *
     * @param academic 学历
     * @return 学历
     */
    public static String parseAcademic(String academic) {
        if (StringUtils.isBlank(academic)) {
            return null;
        }
        AcademicEnum academicEnum = AcademicEnum.getByDesc(academic);
        if (academicEnum != null) {
            return academicEnum.getDesc();
        }
        switch (academic) {
            case "高中及中专": return "高中";
            case "高中以下": return "初中";
            case "专科": return "大专";
            default: return "其他";
        }
    }

    /**
     * 解析第三方申请信息
     *
     * @param thirdApplyInfo    第三方申请信息
     * @return  第三方信息模型
     */
    public static ThirdApplyInfoBo parseThirdApplyInfo(String thirdApplyInfo) {
        ThirdApplyInfoBo result = new ThirdApplyInfoBo();
        if (StringUtils.isBlank(thirdApplyInfo) || thirdApplyInfo.startsWith("{")) {
            return result;
        }
        List<JSONObject> jsonArray = JSON.parseArray(thirdApplyInfo, JSONObject.class);
        if (jsonArray.isEmpty()) {
            return result;
        }
        jsonArray.forEach(item -> {
            if (item.containsKey("name")) {
                String name = item.getString("name");
                String value = item.getString("value");
                switch (name) {
                    case "marriage":
                        result.setMarriage(value);
                        break;
                    case "email":
                        result.setEmail(value);
                        break;
                    case "companyName":
                        result.setCompanyName(value);
                        break;
                    case "address":
                        result.setAddress(StringUtils.replace(value, " ", ""));
                        break;
                    case "detailedAddress":
                        result.setDetailAddress(value);
                        break;
                    case "question1":
                        result.setMonthIncome(value);
                        break;
                    case "houseInfo":
                        result.setHouseInfo(value);
                        break;
                    case "educationBackground":
                        result.setEducationBackground(value);
                        break;
                    default:
                        break;
                }
            }
        });
        if (StringUtils.isNotBlank(result.getMonthIncome())) {
            // 1千以下,1-3千,3-5千,5千-1万,1-2万,2万及以上
            switch (result.getMonthIncome()) {
                case "1千以下":
                    result.setIncomeMinLimit(0);
                    result.setIncomeMaxLimit(1000);
                    break;
                case "1-3千":
                    result.setIncomeMinLimit(1000);
                    result.setIncomeMaxLimit(3000);
                    break;
                case "3-5千":
                    result.setIncomeMinLimit(3000);
                    result.setIncomeMaxLimit(5000);
                    break;
                case "5千-1万":
                    result.setIncomeMinLimit(5000);
                    result.setIncomeMaxLimit(10000);
                    break;
                case "1-2万":
                case "1万-2万":
                case "￥10001-20000":
                    result.setIncomeMinLimit(10000);
                    result.setIncomeMaxLimit(20000);
                    break;
                case "2万及以上":
                case "2万以上":
                    result.setIncomeMinLimit(20000);
                    break;
                default:
                    break;
            }
        }
        return result;
    }


    /**
     * 第三方申请信息
     */
    @Data
    public static class ThirdApplyInfoBo {
        /**
         * 婚姻状态
         */
        private String marriage;

        /**
         * 邮箱
         */
        private String email;

        /**
         * 公司名称
         */
        private String companyName;

        /**
         * 居住地址
         */
        private String address;

        /**
         * 详细地址
         */
        private String detailAddress;

        /**
         * 月收入范围：1千以下,1-3千,3-5千,5千-1万,1-2万,2万及以上
         */
        private String monthIncome;

        /**
         * 收入上限
         */
        private Integer incomeMaxLimit;

        /**
         * 收入下限
         */
        private Integer incomeMinLimit;

        /**
         * 居住情况
         */
        private String houseInfo;

        /**
         * 学历
         */
        private String educationBackground;

    }
}
