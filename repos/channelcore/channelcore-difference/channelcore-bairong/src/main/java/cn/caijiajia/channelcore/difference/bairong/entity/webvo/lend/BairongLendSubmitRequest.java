package cn.caijiajia.channelcore.difference.bairong.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BairongLendSubmitRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -1767618351430694673L;
    /**
     * 平台授信流水号
     **/
    @NotNull(message = "‘平台授信流水号’必填")
    private Integer applyId;
    /**
     * 平台借款流水号 (循环额度每次用信时，平台生成新的借款流水号
     * 如果请求失败，用户再次发起时借款时流水号不变
     * )
     **/
    @NotNull(message = "‘平台借款流水号’必填")
    private Integer loanId;
    /**
     * 借款金额（元）
     **/
    @NotNull(message = "‘借款金额’必填")
    @Min(value = 500, message = "借款金额最低500元")
    private Double loanAmount;
    /**
     * 借款周期（月）
     **/
    @NotNull(message = "‘借款周期’必填")
    private Integer loanPeriod;
    /**
     * 借款用途
     **/
    @NotBlank(message = "‘借款用途’必填")
    private String loanReason;
    /**
     * 银行卡号
     **/
    @NotBlank(message = "‘银行卡号’必填")
    private String bankCardNum;
    /**
     * 预留手机号
     **/
    @NotBlank(message = "‘借款预留手机号’必填")
    private String phone;
    /**
     * 身份证号
     **/
    @NotBlank(message = "‘借款身份证号’必填")
    private String cid;
    /**
     * 姓名
     **/
    @NotBlank(message = "‘借款姓名’必填")
    private String name;
    //借款验证码
    private String captcha;

    /**
     * 扩展信息
     */
    private ExtendInfo extendInfo;

    /**
     * 借款人所在地区
     */
    private String loanArea;

    /**
     * 基本信息
     */
    private BasicInfo basicInfo;

    /**
     * 实名信息
     */
    private IdInfo idInfo;

    /**
     * 紧急联系人信息
     */
    private List<ContactInfo> contactInfo;

    /**
     * 补充信息
     */
    private SupplementInfo supplementInfo;

    /**
     * 基本信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BasicInfo {
        /**
         * 注册手机号
         */
        private String phone;
        /**
         * 住宅所在省
         */
        private String houseProvince;
        /**
         * 住宅所在省代码
         */
        private String houseProvinceId;
        /**
         * 住宅所在市
         */
        private String houseCity;
        /**
         * 住宅所在市代码
         */
        private String houseCityId;
        /**
         * 住宅所在区
         */
        private String houseDistrict;
        /**
         * 住宅所在区县代码
         */
        private String houseDistrictId;
        /**
         * 住宅详细地址
         */
        private String houseAddress;
        /**
         * 公司名称
         */
        private String companyName;
        /**
         * 公司所在省
         */
        private String companyProvince;
        /**
         * 公司所在省代码
         */
        private String companyProvinceId;
        /**
         * 公司所在市
         */
        private String companyCity;
        /**
         * 公司所在市代码
         */
        private String companyCityId;
        /**
         * 公司所在区
         */
        private String companyDistrict;
        /**
         * 公司所在区县代码
         */
        private String companyDistrictId;
        /**
         * 公司详细地址
         */
        private String companyAddress;
        /**
         * 学历
         */
        private String degree;
        /**
         * 婚姻状况
         */
        private String marriage;
    }

    /**
     * 实名信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IdInfo {
        /**
         * 姓名
         */
        private String name;
        /**
         * 身份证号码
         */
        private String cid;
        /**
         * 性别
         * 0-女；1-男
         */
        private Integer gender;
        /**
         * 身份证住址
         */
        private String address;
        /**
         * 身份证签发机关
         */
        private String issuedBy;
        /**
         * 身份证有效起始日期
         * 2017.08.21
         */
        private String validStartDate;
        /**
         * 身份证有效截止日期
         * 2037.08.21,
         * 有效期为长期的截止日期会传“2999.01.01”
         */
        private String validEndDate;
        /**
         * 民族
         */
        private String nation;
        /**
         * 更新时间
         * 判断更新时间比当地存储时间新，可以重新拉取身份证图片
         */
        private Long idImageUpdateTime;
    }

    /**
     * 紧急联系人信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContactInfo {
        /**
         * 联系人姓名
         */
        private String name;
        /**
         * 联系人电话
         */
        private String phone;
        /**
         * 联系人关系
         * 见紧急联系人枚举码表
         */
        private String relation;
        /**
         * 联系人顺序
         * 区分第一、第二联系人，第一联系人传1，第二联系人传2
         */
        private Integer sort;
    }

    /**
     * 补充信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SupplementInfo {
        /**
         * 职业
         */
        private String occupation;
    }


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExtendInfo {

        /**
         * 公司名称
         */
        private String companyName;

        /**
         * 公司所在省
         */
        private String companyProvince;

        /**
         * 公司所在省代码
         */
        private String companyProvinceId;

        /**
         * 公司所在市
         */
        private String companyCity;

        /**
         * 公司所在市代码
         */
        private String companyCityId;

        /**
         * 公司所在区
         */
        private String companyDistrict;

        /**
         * 公司所在区县代码
         */
        private String companyDistrictId;

        /**
         * 公司详细地址
         */
        private String companyAddress;

        /**
         * 婚姻状况
         */
        private String marriage;

        /**
         * 职业
         */
        private String occupation;

        /**
         * 住宅所在省
         */
        private String houseProvince;

        /**
         * 住宅所在省代码
         */
        private String houseProvinceId;

        /**
         * 住宅所在市
         */
        private String houseCity;

        /**
         * 住宅所在市代码
         */
        private String houseCityId;

        /**
         * 住宅所在区
         */
        private String houseDistrict;

        /**
         * 住宅所在区县代码
         */
        private String houseDistrictId;

        /**
         * 住宅详细地址
         */
        private String houseAddress;


    }
}
