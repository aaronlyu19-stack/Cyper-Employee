package cn.caijiajia.channelcoreapi.repository.po;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.access.*;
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
 * 撞库记录
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/2
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "access_record")
public class AccessRecord {

    @Id
    @Column(name = "id")
    private Long id;
    /**
     * 撞库请求流水号
     */
    @Column(name = "request_serial")
    private String requestSerial;
    /**
     * 内部流水号
     */
    @Column(name = "biz_serial_no")
    private String bizSerialNo;
    /**
     * 渠道
     */
    @Column(name = "channel")
    private String channel;
    /**
     * 撞库场景
     */
    @Column(name = "access_scene")
    private AccessScene accessScene;
    /**
     * 撞库方式
     */
    @Column(name = "access_type")
    private AccessType accessType;
    /**
     * 撞库要素
     */
    @Column(name = "access_factor")
    private AccessFactor accessFactor;
    /**
     * 手机号
     */
    @Column(name = "mobile")
    private String mobile;
    /**
     * 身份证号
     */
    @Column(name = "id_no")
    private String idNo;
    /**
     * 手机号
     */
    @Column(name = "channel_mobile")
    private String channelMobile;
    /**
     * 身份证号
     */
    @Column(name = "channel_id_no")
    private String channelIdNo;
    /**
     * 手机号md5
     */
    @Column(name = "mobile_md5")
    private String mobileMd5;
    /**
     * 身份证md5
     */
    @Column(name = "id_no_md5")
    private String idNoMd5;
    /**
     * 姓名+身份证md5
     */
    @Column(name = "name_id_no_md5")
    private String nameIdNoMd5;
    /**
     * 还呗用户uid
     */
    @Column(name = "uid")
    private String uid;
    /**
     * 撞库结果
     */
    @Column(name = "access_status")
    private AccessStatus accessStatus;
    /**
     * 风险撞库结果
     */
    @Column(name = "risk_access_result")
    private Indicator riskAccessResult;
    /**
     * 风险返回码
     */
    @Column(name = "risk_add_code")
    private String riskAddCode;
    /**
     * 轻资产撞库结果
     */
    @Column(name = "light_access_result")
    private Indicator lightAccessResult;
    /**
     * 撞库说明
     */
    @Column(name = "code")
    private ResponseEnum code;
    /**
     * 撞库说明
     */
    @Column(name = "message")
    private String message;
    /**
     * 撞库方式
     */
    @Column(name = "access_way")
    private AccessWay accessWay;
    /**
     * 扩展属性
     */
    @Column(name = "access_info")
    private String accessInfo;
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
}
