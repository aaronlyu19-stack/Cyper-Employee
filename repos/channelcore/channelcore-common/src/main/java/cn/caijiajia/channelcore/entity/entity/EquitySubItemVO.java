

package cn.caijiajia.channelcore.entity.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 权益信息
 *
 * @author XIAYU
 * @create 2025/02/14 16:53
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class EquitySubItemVO {

    /**
     * 权益编码
     */
    private String equityCode;

    /**
     * 权益类型
     */
    private String equityType;

    /**
     * 权益模型
     */
    private String equityModel;

    /**
     * 权益名称
     */
    private String equityName;

    /**
     * 权益价值
     */
    private Integer equityValue;

    /**
     * 权益内部价值
     */
    private Integer equityInternalValue;

    /**
     * 权益数量
     */
    private Integer equityNum;

    /**
     * 金额优惠金额
     */
    private Integer savingAmount;

    /**
     * 权益详情链接
     */
    private String equityDetailUrl;

    /**
     * 是否外部权益
     */
    private boolean isExternalEquity;

    /**
     * 权益包内的权益
     */
    private List<EquityItemInfoVO> equityItems;

    /**
     * 已使用权益内容
     */
    private List<EquityItemUsedInfoVO> usedEquityItems;
}
