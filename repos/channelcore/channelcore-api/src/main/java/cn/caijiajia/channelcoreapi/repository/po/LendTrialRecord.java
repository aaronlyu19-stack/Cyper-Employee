package cn.caijiajia.channelcoreapi.repository.po;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendScene;
import cn.caijiajia.channelcoreapi.constants.lend.LendTrialStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 借款试算记录
 *
 * @author liuchenglong
 * @date 2025-02-20 14:14
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "lend_trial_record")
public class LendTrialRecord {

    /**
     * 主键
     */
    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 渠道交易号
     * 试算流水号
     */
    @Column(name = "request_serial")
    private String channelLendTrialSerial;

    /**
     * API渠道
     */
    @Column(name = "channel")
    private String channel;

    /**
     * 渠道用户id
     */
    @Column(name = "cuid")
    private String cuid;

    /**
     * 内部用户id
     */
    @Column(name = "uid")
    private String uid;

    /**
     * 额度
     * 借款金额
     */
    @Column(name = "lend_amount")
    private Integer lendAmount;

    /**
     * 借款期数
     */
    @Column(name = "stage")
    private Integer stage;

    /**
     * 银行
     * 借款路由后有值
     */
    @Column(name = "bank")
    private String bank;

    /**
     * 资方id
     * 借款路由后有值
     */
    @Column(name = "asset_id")
    private String assetId;

    /**
     * 处理状态
     * FAIL：试算失败
     * SUCCESS：试算成功
     */
    @Column(name = "lend_trial_status")
    private LendTrialStatus lendTrialStatus;

    /**
     * 优惠券id
     */
    @Column(name = "coupon_id")
    private String couponId;

    @Column(name = "lend_scene")
    private LendScene lendScene;

    /**
     * 结果码
     */
    @Column(name = "code")
    private ResponseEnum code;

    /**
     * 结果信息
     */
    @Column(name = "message")
    private String message;

    /**
     * 借款路由结果
     * 业务BO，二次场景使用
     */
    @Column(name = "lend_route_info")
    private String lendRouteInfo;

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
     * 权益code
     */
    @Column(name = "equity_code")
    private String equityCode;

    /**
     * 权益token
     */
    @Column(name = "equity_token")
    private String equityToken;

    /**
     * 权益产品code
     */
    @Column(name = "product_code")
    private String productCode;

}
