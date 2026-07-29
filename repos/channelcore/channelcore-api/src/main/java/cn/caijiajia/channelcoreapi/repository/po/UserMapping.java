package cn.caijiajia.channelcoreapi.repository.po;

import cn.caijiajia.channelcoreapi.constants.Indicator;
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
 * 用户映射表
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/2
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "user_mapping")
public class UserMapping {

    @Id
    @Column(name = "id")
    private Long id;
    /**
     * 渠道
     */
    @Column(name = "channel")
    private String channel;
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
     * 姓名
     */
    @Column(name = "name")
    private String name;
    /**
     * 手机号
     */
    @Column(name = "mobile")
    private String mobile;
    /**
     * 手机号md5
     */
    @Column(name = "mobile_md5")
    private String mobileMd5;
    /**
     * 身份证号
     */
    @Column(name = "id_no")
    private String idNo;
    /**
     * 身份证号md5
     */
    @Column(name = "id_no_md5")
    private String idNoMd5;
    /**
     * 姓名+身份证md5
     */
    @Column(name = "name_id_no_md5")
    private String nameIdNoMd5;
    /**
     * 最新扣款卡
     */
    @Column(name = "last_repay_card")
    private String lastRepayCard;
    /**
     * 最新放款卡
     */
    @Column(name = "last_lend_card")
    private String lastLendCard;
    /**
     * 是否注销
     */
    @Column(name = "closed")
    private Indicator closed;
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
