package cn.caijiajia.hbloandeal.lend.v3;

import cn.caijiajia.vipship.common.constant.VipProductClassEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Map;


/**
 * 会员信息
 *
 * @author gyk
 * @date 2021/12/22
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VipInfo {

    /**
     * VIP Hold 单需求引入的版本号
     * 版本 < 2: 历史兼容模式（vipInfo 存在即表示勾选）
     * 版本 >= 2: 明确语义模式（需显式设置 hasSelected/hasShowed 等字段）
     */
    private static final int VIP_HOLD_VERSION = 2;

    @ApiModelProperty("当前传参版本，每当有参数变更时，版本应该累加：vip hold 单需求版本号2；")
    private Integer version;

    @ApiModelProperty("用户Id")
    private String uid;

    @ApiModelProperty("请求Id")
    private String requestId;

    @ApiModelProperty("会员类型：默认惠享会员类型")
    private String vipProductClass;

    @Getter(AccessLevel.NONE)  // 禁用 Lombok 自动生成的 getter
    @ApiModelProperty("是否勾选会员：null表示历史版本，true/false表示明确的勾选状态")
    private Boolean hasSelected;

    @Getter(AccessLevel.NONE)  // 禁用 Lombok 自动生成的 getter
    @ApiModelProperty("是否露出会员：null表示历史版本，true/false表示明确的露出状态")
    private Boolean hasShowed;

    @ApiModelProperty("会员产品")
    private String vipProduct;

    @ApiModelProperty("渠道")
    private String channel;

    @ApiModelProperty("优惠券Id")
    private String couponId;

    @ApiModelProperty("流水")
    private String relationSerial;

    /**
     * 该字段当前前端传的是借款类型
     */
    @ApiModelProperty("场景")
    private String scene;

    /**
     * 会员购买场景类型，代表用户是在哪里勾选购买的会员，透传给会员系统
     */
    @ApiModelProperty("会员购买场景类型")
    private String sceneType;

    /**
     * 会员勾选所在步骤
     */
    @ApiModelProperty("会员勾选所在步骤")
    private String selectStep;

    @ApiModelProperty("token")
    private String token;

    @ApiModelProperty("公共参数:服务端自己拼装")
    private Map<String, Object> commonParams;

    /**
     * 获取是否勾选会员
     * @return true 勾选 | false 未勾选 | null 历史版本
     */
    public Boolean getHasSelected() {
        if (version == null || version < VIP_HOLD_VERSION) {
            // vip hold 版本前,如果 vipInfo 有值,那么是勾选了会员的
            return true;
        }
        return hasSelected;
    }

    /**
     * 获取是否露出会员
     * @return true 露出 | false 未露出 | null 历史版本
     */
    public Boolean getHasShowed() {
        if (version == null || version < VIP_HOLD_VERSION) {
            // vip hold 版本前,如果 vipInfo 有值,默认认为已露出
            return true;
        }
        return hasShowed;
    }

    /**
     * 获取会员产品类型
     * @return 会员产品类型
     */
    public String getVipProductClass() {
        if (version == null || version < VIP_HOLD_VERSION) {
            // vip hold 版本前,如果 vipInfo 有值,默认为惠享会员产品
            return VipProductClassEnum.VIPSHIP.name();
        }
        return vipProductClass;
    }

}
