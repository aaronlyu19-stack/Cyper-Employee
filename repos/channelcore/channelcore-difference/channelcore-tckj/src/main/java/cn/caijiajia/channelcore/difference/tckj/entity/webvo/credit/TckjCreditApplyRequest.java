package cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 58同城授信请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjCreditApplyRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -7993863332879393320L;
    /**
     * 订单编号
     */
    @NotNull(message = "订单编号不能为空")
    private Long orderId;
    /**
     * 订单基本信息
     */
    @Valid
    @NotNull(message = "订单基本信息不能为空")
    private OrderInfo orderInfo;
    /**
     * 补充信息
     */
    @NotNull(message = "补充信息不能为空")
    private AddInfo addInfo;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String openId;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddInfo implements Serializable {
        private static final long serialVersionUID = 1877270139338638102L;
        /**
         * 用户信息
         */
        @Valid
        @NotNull(message = "用户信息不能为空")
        private UserInfo userInfo;
        /**
         * 活体信息
         */
        @Valid
        @NotNull(message = "活体信息不能为空")
        private LivingInfo livingInfo;
        /**
         * 身份证信息
         */
        @Valid
        @NotNull(message = "身份证信息不能为空")
        private IdcardInfo idcardInfo;
        /**
         * 设备信息
         */
        private Device device;
        /**
         * 扩展信息
         */
        private ExtendInfo extendInfo;

    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExtendInfo implements Serializable {
        private static final long serialVersionUID = -2020710248917805500L;
        /**
         * 是否高质量用户(贷中补件)
         */
        private Integer isHighQuality = 0;
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Device implements Serializable {
        private static final long serialVersionUID = 6248989789349928262L;
        /**
         * 用户ip
         */
        private String ip;
        /**
         * 操作系统
         */
        private String os;
        /**
         * 品牌
         */
        private String brand;
        /**
         * 型号
         */
        private String model;
        /**
         * imei
         */
        private String imei;
        /**
         * mac地址
         */
        private String mac;
        /**
         * 设备id
         */
        private String deviceId;
        /**
         * 纬度
         */
        private String lat;
        /**
         * 经度
         */
        private String lon;
        /**
         * 来源
         */
        private String from;
        /**
         * 来源浏览器类型
         */
        private String fromBrowser;
        /**
         * 浏览器ua
         */
        private String ua;
        /**
         * 屏幕分辨率
         */
        private String resolutionRatio;
        /**
         * 操作系统版本
         */
        private String osVersion;
        /**
         * 网络类型
         */
        private String networkType;
        /**
         * ios设备独有的广告标识符
         */
        private String idfa;
        /**
         * 总内存
         */
        private String totalMemory;

    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IdcardInfo implements Serializable {
        private static final long serialVersionUID = 6334202693315000661L;
        /**
         * 身份证正面
         */
        @NotBlank(message = "身份证正面不能为空")
        private String idFront;
        /**
         * 身份证反面
         */
        @NotBlank(message = "身份证反面不能为空")
        private String idBack;
        /**
         * 正面完整性
         */
        private String frontCompleteness;
        /**
         * 反面完整性
         */
        private String backCompleteness;
        /**
         * 性别
         */
        private String ocrGender;
        /**
         * 身份证地址
         */
        private String ocrAddress;
        /**
         * 正面合法性
         */
        private String frontLegality;
        /**
         * 民族
         */
        private String ocrNationality;
        /**
         * 坐标
         */
        private String backCardRect;
        /**
         * 身份证号
         */
        private String ocrIdcardNo;
        /**
         * 身份证姓名
         */
        private String ocrName;
        /**
         * 签发机关
         */
        private String ocrIssuedBy;
        /**
         * 身份证有效期结束
         */
        private String ocrValidDateEnd;
        /**
         * 反面合法性
         */
        private String backLegality;
        /**
         * 身份证有效期开始
         */
        private String ocrValidDateStart;
        /**
         * 身份证卡片坐标（起始坐标为照片左上角）
         */
        private String frontCardRect;
        /**
         * 完成时间
         */
        @NotNull(message = "完成时间不能为空")
        private Long finishTime;
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LivingInfo implements Serializable {
        private static final long serialVersionUID = -2341091835921980967L;
        /**
         * 活体照片
         */
        @NotBlank(message = "活体照片不能为空")
        private String livingPhoto;
        /**
         * 分数
         */
        @NotBlank(message = "分数不能为空")
        private String livingScore;
        /**
         * face++分数
         */
        private String confidence;
        /**
         * Face++SDK的结果
         */
        private String creditResult;
        /**
         * Face++千分之一阈值
         */
        private String oneE3;
        /**
         * Face++万分之一阈值
         */
        private String oneE4;
        /**
         * Face++十万分之一阈值
         */
        private String oneE5;
        /**
         * Face++百万分之一阈值
         */
        private String oneE6;
        /**
         * face++结果
         */
        private String attackResult;
        /**
         * 完成时间
         */
        @NotNull(message = "完成时间不能为空")
        private Long finishTime;

        private String attackScore;
        private String attackThreshold;
        private String thresholds;
        private String result_code;
        private String attack_result;

    }


    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo implements Serializable {
        private static final long serialVersionUID = 1370245643203981999L;
        /**
         * 生日
         */
        @NotBlank(message = "生日不能为空")
        private String birthday;
        /**
         * 学历
         */
        @NotBlank(message = "学历不能为空")
        private String education;
        /**
         * 工作性质
         */
        @NotBlank(message = "工作性质不能为空")
        private String nature;
        /**
         * 收入
         */
        @NotBlank(message = "收入不能为空")
        private String income;
        /**
         * 借款用途
         */
        @NotNull(message = "借款用途不能为空")
        private Integer purpose;
        /**
         * 婚姻
         */
        @NotNull(message = "婚姻不能为空")
        private Integer marriage;
        /**
         * 省
         */
        @NotBlank(message = "省不能为空")
        private String province;
        /**
         * 市
         */
        @NotBlank(message = "市不能为空")
        private String city;
        /**
         * 区
         */
        @NotBlank(message = "区不能为空")
        private String area;
        /**
         * 居住地址
         */
        @NotBlank(message = "居住地址不能为空")
        private String address;
        /**
         * 联系人
         */
        @Valid
        @NotNull(message = "联系人不能为空")
        private List<Relation> relation;
        /**
         * 公司名称
         */
        private String company;
        /**
         * 公司地址
         */
        private String companyAddress;
        /**
         * 意向期数
         */
        private Integer applyTerm;
        /**
         * 意向金额
         */
        private Integer applyAmount;
        /**
         * 银行卡号
         */
        private String bankCard;
        /**
         * 银行预留手机号
         */
        private String bankCardPhone;
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Relation implements Serializable {
        private static final long serialVersionUID = 9074768009333292992L;
        /**
         * 联系人关系
         */
        @NotBlank(message = "联系人关系不能为空")
        private String relationShip;
        /**
         * 联系人姓名
         */
        @NotBlank(message = "联系人姓名不能为空")
        private String relationName;
        /**
         * 联系人手机号
         */
        @NotBlank(message = "联系人手机号不能为空")
        private String relationPhone;
    }


    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderInfo implements Serializable {
        private static final long serialVersionUID = 8573018126032859157L;
        /**
         * 姓名
         */
        @NotBlank(message = "姓名不能为空")
        private String userName;
        /**
         * 身份证
         */
        @NotBlank(message = "身份证不能为空")
        private String idCard;
        /**
         * 用户手机号码
         */
        @NotBlank(message = "用户手机号码不能为空")
        private String phone;
        /**
         * 订单创建时间
         */
        @NotNull(message = "订单创建时间不能为空")
        private Long createTime;
        /**
         * 产品ID
         */
        @NotNull(message = "产品ID时间不能为空")
        private Integer productId;
    }
}
