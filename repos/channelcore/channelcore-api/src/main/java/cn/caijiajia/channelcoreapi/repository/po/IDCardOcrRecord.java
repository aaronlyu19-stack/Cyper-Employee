package cn.caijiajia.channelcoreapi.repository.po;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.credit.OcrSceneType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * <pre>
 * 授信进件ocr识别记录
 * </pre>
 *
 * @author lianting
 * @date 2025/06/10
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "id_card_ocr_record")
public class IDCardOcrRecord {

    @Id
    @Column(name = "id")
    private Long id;
    /**
     * ocr场景类型：1 授信 2 借款
     */
    @Column(name = "scene_type")
    private OcrSceneType scene_type;
    /**
     * 渠道用户id
     */
    @Column(name = "cuid")
    private String cuid;
    /**
     * 还呗用户uid
     */
    @Column(name = "uid")
    private String uid;
    /**
     * 渠道
     */
    @Column(name = "channel")
    private String channel;
    /**
     * 进件请求流水号
     */
    @Column(name = "biz_serial")
    private String bizSerial;
    /**
     * 身份证地址
     */
    @Column(name = "address")
    private String address;
    /**
     * 生日
     */
    @Column(name = "birthday")
    private String birthday;
    /**
     * 身份证号
     */
    @Column(name = "id_card_no")
    private String idCardNo;
    /**
     * 性别
     */
    @Column(name = "gender")
    private String gender;
    /**
     * 姓名
     */
    @Column(name = "name")
    private String name;
    /**
     * 民族
     */
    @Column(name = "nation")
    private String nation;
    /**
     * 签发机关
     */
    @Column(name = "agency")
    private String agency;
    /**
     * 有效期
     */
    @Column(name = "valid_date")
    private String validDate;
    /**
     * 供应商
     */
    @Column(name = "supplier_name")
    private String supplierName;
    /**
     * 1001 识别成功 1002 识别失败 1003验证成功 1004验证失败
     */
    @Column(name = "res_code")
    private String resCode;
    /**
     * 创建人
     */
    @Column(name = "created_by")
    private String createdBy;
    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    /**
     * 更新人
     */
    @Column(name = "updated_by")
    private String updatedBy;
}
