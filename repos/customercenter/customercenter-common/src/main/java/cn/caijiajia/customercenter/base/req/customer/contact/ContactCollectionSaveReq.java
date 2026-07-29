package cn.caijiajia.customercenter.base.req.customer.contact;

import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.customercenter.base.enums.ContactSourceSceneEnum;
import cn.caijiajia.customercenter.base.enums.PhoneTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

/**
 * 号码服务对象，用来存储收集到的与uid有关的所有联系号码
 *
 * @author 黄士民
 * @date 2024/5/8 20:53
 */
@Getter
@Setter
@NoArgsConstructor
public class ContactCollectionSaveReq {

    @Builder
    public ContactCollectionSaveReq(String uid, String customerNo, String channel, ContactSourceSceneEnum sourceScene, String sourceSystem, List<PhoneInfo> phoneInfoList) {
        this.uid = uid;
        this.customerNo = customerNo;
        this.channel = channel;
        this.sourceScene = sourceScene;
        this.sourceSystem = sourceSystem;
        this.phoneInfoList = phoneInfoList;
    }

    /**
     * 用户uid
     */
    @NotNull(message = "用户uid不能为空")
    @NotEmpty(message = "用户uid不能为空")
    @Size(min = 1, message = "用户uid长度有误")
    @ApiModelProperty("用户uid")
    private String uid;

    /**
     * 客户ID
     */
    @ApiModelProperty("客户ID")
    private String customerNo;

    /**
     * 渠道
     */
    @ApiModelProperty("渠道, 默认hb")
    private String channel;

    /**
     * 来源场景,使用ContactSourceSceneEnum.covertSourceScene方法，转换为标准枚举
     */
    @NotNull(message = "来源场景不能为空")
    @ApiModelProperty("来源场景")
    private ContactSourceSceneEnum sourceScene;

    /**
     * 来源应用
     */
    @NotNull(message = "来源应用不能为空")
    @NotEmpty(message = "来源应用不能为空")
    @ApiModelProperty("查询uid")
    private String sourceSystem;

    /**
     * 联系方式list
     */
    @NotEmpty(message = "联系方式不能为空")
    @ApiModelProperty("联系方式list")
    private List<PhoneInfo> phoneInfoList;

    @Data
    public static class PhoneInfo {

        public PhoneInfo() {
        }

        @Builder
        public PhoneInfo(String phone, PhoneTypeEnum phoneType, ContactRelationEnum useRelation, String useName, Date createdAt, String extendInfo) {
            this.phone = phone;
            this.phoneType = phoneType;
            this.useRelation = useRelation;
            this.useName = useName;
            this.createdAt = createdAt;
            this.extendInfo = extendInfo;
        }

        /**
         * 号码
         */
        @NotNull(message = "手机号不能为空")
        @NotEmpty(message = "手机号不能为空")
        @ApiModelProperty("号码")
        private String phone;
        /**
         * 号码类型
         */
        @NotNull(message = "号码类型不能为空")
        @ApiModelProperty("号码类型")
        private PhoneTypeEnum phoneType;
        /**
         * 号码关系
         */
        @NotNull(message = "号码关系不能为空")
        @ApiModelProperty("号码关系")
        private ContactRelationEnum useRelation;

        /**
         * 号码使用者姓名
         */
        @ApiModelProperty("号码使用者姓名")
        private String useName;

        /**
         * 创建时间 如果是存量数据，需要传入这个参数，表明创建时间。
         */
        @ApiModelProperty("创建时间")
        private Date createdAt;

        /**
         * 扩展信息
         */
        @ApiModelProperty("扩展信息")
        private String extendInfo;
    }
}
