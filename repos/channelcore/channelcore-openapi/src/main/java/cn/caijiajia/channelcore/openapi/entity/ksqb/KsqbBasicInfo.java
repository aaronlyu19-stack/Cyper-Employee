package cn.caijiajia.channelcore.openapi.entity.ksqb;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

/**
 * 快手基本信息
 *
 * @author wuxiaoxing
 * @date 2024/5/11 18:30
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KsqbBasicInfo {
    /**
     * 借款人身份证号
     */
    @JSONField(name = "id_card_no")
    private String idCardNo;
    /**
     * 借款人姓名
     */
    @JSONField(name = "loan_person_name")
    private String loanPersonName;
    /**
     * 身份证正面base64（人脸）
     */
    @JSONField(name = "id_card_front_pic_base64")
    private String idCardFrontPicBase64;
    /**
     * 身份证正面文件后缀
     */
    @JSONField(name = "id_card_front_pic_extension")
    private String idCardFrontPicExtension;
    /**
     * 身份证正面base64（国徽）
     */
    @JSONField(name = "id_card_back_pic_base64")
    private String idCardBackPicBase64;
    /**
     * 身份证反面文件后缀
     */
    @JSONField(name = "id_card_back_pic_extension")
    private String idCardBackPicExtension;
    /**
     * 性别
     */
    @JSONField(name = "gender")
    private String gender;
    /**
     * 身份证上地址
     */
    @JSONField(name = "address")
    private String address;
    /**
     * 签发机关
     */
    @JSONField(name = "authority")
    private String authority;
    /**
     * 身份证起始时间
     */
    @JSONField(name = "card_valid_start")
    private String cardValidStart;
    /**
     * 身份证结束时间
     */
    @JSONField(name = "card_valid_end")
    private String cardValidEnd;
    /**
     * 民族
     */
    @JSONField(name = "nation")
    private String nation;
}
