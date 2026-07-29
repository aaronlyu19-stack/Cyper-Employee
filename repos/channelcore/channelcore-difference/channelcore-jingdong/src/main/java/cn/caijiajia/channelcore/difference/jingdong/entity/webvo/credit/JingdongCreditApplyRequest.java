package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <strong>审核申请</strong>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongCreditApplyRequest extends JingdongRequestBody {
    private static final long serialVersionUID = 668644073679668458L;

    @NotBlank(message = "申请单号不能为空")
    private String applyNo;

    @NotBlank(message = "申请时间不能为空")
    private String applyTime;

    @NotBlank(message = "产品 ID不能为空")
    private String productId;

    /**申请金额 */
    private Integer applyAmount;

    /**申请期数 */
    private String applyPeriod;

    /**回调地址 */
    private String notifyUrl;

    @NotNull(message = "‘用户信息’不能为空")
    @Valid
    private UserInfo userInfo;

    /** 银行卡信息*/
    private  BankCardInfo bankCardInfo;

    /** 身份证 OCR 信息*/
    @NotNull(message = "‘身份证OCR信息’不能为空")
    @Valid
    private OcrInfo ocrInfo;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {

        @NotBlank(message = "用户ID不为空")
        private String userId;

        @NotBlank(message = "用户姓名不为空")
        private String username;

        @NotBlank(message = "身份证号不为空")
        private String certNo;

        /** 用户证件类型*/
        private String certType;

        /** 国籍*/
        private String nationality;

        /** 联系电话*/
        private String userTel;

        /** 常用居住地 址-省*/
        private String homeAddressProvince;

        /** 常用居住地 址-市*/
        private String homeAddressCity;

        /** 常用居住地 址-区*/
        private String homeAddressArea;

        /** 常用居住地-县*/
        private String homeAddressCountry;

        /** 常用居住地 址-详细 省市区县汇总地址*/
        private String homeAddressDetail;

        /** 单位名称*/
        private String unitName;

        /** 单位电话*/
        private String unitTel;

        /** 学历
         *
         * MIDDLESCHOOL
         * 初中
         *
         * HIGHSCHOOL
         * 高中/中专
         *
         * JUNIORCOLLEGE
         * 大专
         * UNDERGRADUATE
         * 本科
         * MASTER
         * 硕士
         * DOCTOR
         * 博士及以上
         * OTHERS
         * 其他
         * */
        private String education;

        /** 婚姻状况
         * UNMARRIED
         * 未婚
         *
         * MARRIED
         * 已婚
         *
         * MARRIED_CHILD
         * 已婚有子女
         * MARRIED_NO_CHILD
         * 已婚无子女
         * DIVORCE
         * 离婚
         * WIDOWED
         * 丧偶
         * */
        private String marriage;

        /** 职业*/
        private String profession;

        /** 紧急联系人*/
        private List<EmergInfo> emergList;

    }

    /**
     * ocr解析的结果
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OcrInfo {
        @NotBlank(message = "‘姓名’不为空")
        private String name;

        @NotBlank(message = "‘性别’不为空")
        private String sex;

        @NotBlank(message = "‘民族’不能为空")
        private String ethnicGroups;

        @NotBlank(message = "‘住址’不能为空")
        private String address;

        @NotBlank(message = "‘证件号’不能为空")
        private String idNumber;

        @NotBlank(message = "‘有效期’不为空")
        private String validDate;

        @NotBlank(message = "‘签发地’不能为空")
        private String signPlace;


    }

    /**
     * 图片信息
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Image {
        private String imageStatus;

        private String imageType;

        @NotBlank(message = "‘图片地址’不能为空")
        private String imageUrl;

    }


    /**
     * 银行卡解析的结果
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BankCardInfo {
        @NotBlank(message = "‘银行编号’不为空")
        private String bankNo;

        @NotBlank(message = "‘银行名称’不为空")
        private String bankName;

        @NotBlank(message = "‘用户证件类型’不能为空")
        private String certificateType;

        @NotBlank(message = "‘用户证件编号’不能为空")
        private String certificateNo;

        @NotBlank(message = "‘手机号’不能为空")
        private String userTel;

        @NotBlank(message = "‘姓名’不为空")
        private String username;

        @NotBlank(message = "‘卡号’不能为空")
        private String cardNo;

        /** 代扣协议编号 */
        private String agreementNo;

    }


    /**
     * 紧急联系人信息
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmergInfo {
        @NotBlank(message = "‘姓名’不能为空")
        private String emergName;


        /**
         *
         * PARENT
         *  父母
         *
         * SPOUSE
         *  配偶
         *
         * CHILDREN
         * 子女
         *
         * KINSMAN
         * 亲戚
         *
         *
         * CLASSMATE
         * 同学
         *
         * COLLEAGUE
         * 同事
         * FRIEND
         * 朋友
         * */
        @NotBlank(message = "‘关系’不能为空")
        private String emergRelation ;

        @NotBlank(message = "‘电话号码’不能为空")
        private String emergTel;

    }

}
