package cn.caijiajia.channelcore.difference.vivo.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoCreditApplyRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 668644025749668458L;
    @NotBlank(message = "vivo用户id不能为空")
    private String openId;

    @NotBlank(message = "用户授信申请案件编号不能为空")
    private String creditRefNo;

    @NotBlank(message = "业务时间不能为空")
    private String businessTime;

    @NotNull(message = "用户增信信息不能为空")
    @Valid
    private UserInfo userInfo;

    //扩展字段
    @NotNull(message = "扩展字段不能为空")
    private Map<String, Object> extendInfo;


    /**
     * 用户增信信息
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        @NotBlank(message = "用户id不能为空")
        private String openId;

        @NotBlank(message = "身份证号码不能为空")
        private String idNo;

        private String dateOfBirth;

        @NotBlank(message = "性别不能为空")
        private String userSex;

        @NotBlank(message = "姓名不能为空")
        private String userName;

        private AddressInfo nativePlace;

        private String validThroughStart;

        private String validThrough;

        private String nation;

        private AddressInfo dwellingPlace;

        private String authority;

        private String bankCardNo;

        @NotBlank(message = "银行预留手机号不能为空")
        private String bankMobile;

        //单位名称
        private String companyName;

        //单位地址
        private AddressInfo companyAddress;

        //行业
        private String industryType;

        //学历
        private String degree;

        //亲属关系
        private String contactRelationship;

        //亲属姓名
        private String contactName;

        //亲属电话
        private String contactMobile;

    }

    /**
     * 地址信息 AddressInfo
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddressInfo {

        @NotBlank(message = "省不能为空")
        private String province;

        @NotBlank(message = "市不能为空")
        private String city;

        @NotBlank(message = "区不能为空")
        private String district;

        private String detailedAddress;

    }

}
