package cn.caijiajia.channelcoreapi.domain.access;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.access.AccessFactor;
import cn.caijiajia.channelcoreapi.constants.access.AccessScene;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.constants.access.AccessType;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccessBO;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 撞库业务对象定义
 *
 * @author 黄士民
 * @date 2025/1/13 19:04
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public class AccessBO extends BaseBO {
    /**
     * 渠道
     */
    @NotBlank(message = "渠道不能为空")
    private String channel;

    /**
     * 渠道用户id
     */
    private String cuid;

    /**
     * 内部用户id
     */
    private String uid;

    /**
     * 撞库流水号
     */
    @NotBlank(message = "撞库流水号不能为空")
    private String channelAccessSerial;

    /**
     * 内部流水号
     */
    private String bizSerialNo;
    /**
     * 撞库场景
     **/
    @NotNull(message = "accessScene不能为空")
    private AccessScene accessScene;
    /**
     * 授信内部流水号
     **/
    private String lawId;
    /**
     * 撞库类型
     **/
    private AccessType accessType;
    /**
     * 撞库要素
     **/
    private AccessFactor accessFactor;
    /**
     * 手机号md5
     **/
    private String mobileMd5;
    /**
     * 身份证md5
     **/
    private String idNoMd5;
    /**
     * 姓名+身份证md5
     */
    private String nameIdNoMd5;
    /**
     * 姓名
     **/
    private String name;
    /**
     * 手机号
     **/
    private String mobile;
    /**
     * 身份证号
     **/
    private String idNo;
    /**
     * 渠道手机号
     **/
    private String channelMobile;
    /**
     * 渠道身份证号
     **/
    private String channelIdNo;

    /**
     * 撞库渠道扩展输入项
     */
    private AccessExtendFacts accessExtendFacts;


    //=== 返回字段 ===

    /**
     * 最终的撞库结果
     */
    private AccessStatus accessStatus;

    /**
     * 风险撞库结果
     */
    private RiskAccessBO riskAccessBO;

    /**
     * 轻资产撞库结果
     */
    private List<LightAccessBO> lightAccessBOS;

    /**
     * 下次可撞库时间
     */
    private String nextAccessTime;

    /**
     * 重资产风险审核结果
     */
    private Indicator riskAccessResult;

    /**
     * 重资产风险审核结果码
     */
    private String riskAddCode;

    /**
     * 轻资产风险审核结果
     */
    private Indicator lightAccessResult;

    /**
     * 渠道撞库时间
     */
    private LocalDateTime channelAccessTime;

    /**
     * 产品码
     */
    private String productCode;

    /**
     * 资产ID
     */
    private String assetId;

    /**
     * 调用HB客户中心，根据hash类型 + md5查询匹配的所有数据返回
     */
    private Indicator userHashFromHbCustomerCenter;

}
