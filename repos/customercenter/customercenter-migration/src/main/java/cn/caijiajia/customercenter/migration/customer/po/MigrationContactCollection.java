package cn.caijiajia.customercenter.migration.customer.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import java.util.Date;

/**
 * 号码服务表(主要是贷后写入的号码)
 *
 * @author 黄士民
 * @date 2024/5/8 16:43
 */
@Getter
@Setter
public class MigrationContactCollection implements ISynData {
    /**
     * 自增主键
     */
    @Id
    private Long id;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 客户ID
     */
    private String customerNo;
    /**
     * 渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段
     */
    private String channel;
    /**
     * 手机号码
     */
    private String mobile;
    /**
     * 手机号码md5
     */
    private String mobileMd5;
    /**
     * 号码的sha256
     */
    private String mobileSha256;
    /**
     * 号码类别
     */
    private String phoneCategory;
    /**
     * 号码类型
     */
    private String phoneType;
    /**
     * 来源场景
     */
    private String sourceScene;
    /**
     * 来源应用
     */
    private String sourceSystem;
    /**
     * 号码使用者和用户关系
     */
    private String useRelation;
    /**
     * 号码使用者姓名
     */
    private String useName;
    /**
     * 扩展信息
     */
    private String extendInfo;
    /**
     * 最新记录标识 1：最新 其他：不是最新
     */
    private String phoneTypeLatest;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
