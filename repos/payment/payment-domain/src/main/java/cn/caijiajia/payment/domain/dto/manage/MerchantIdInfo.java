package cn.caijiajia.payment.domain.dto.manage;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-06-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantIdInfo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 支付渠道
     */
    @NotNull(message = "payChannel 不能为空")
    private PayChannelEnum payChannel;
    /**
     * 商户号
     */
    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;
    /**
     * 商户名称
     */
    @NotBlank(message = "merchantName 不能为空")
    private String merchantName;
    /**
     * 商户描述，内容可为空
     */
    @NotNull(message = "merchantDesc 不能为空")
    private String merchantDesc;
    /**
     * 支持分账
     */
    @ApiModelProperty("支持分账")
    private Boolean supportShare;
    /**
     * 商户基本配置
     */
    @NotNull(message = "fieldMap 不能为空")
    private Map<String, PayChannelField> fieldMap;

    /**
     * 商户基本配置加密字段
     */
    private Map<String, PayChannelField> fieldMapEncrypt;

    /**
     * 创建者
     */
    @NotBlank(message = "createdBy 不能为空")
    private String createdBy;
    /**
     * 更新者
     */
    @NotBlank(message = "updatedBy 不能为空")
    private String updatedBy;



    private Date updatedAt;

    private Date createdAt;

    private String merchantConfig;

    private String merchantConfigEncrypt;

    private Boolean enabled;

    private String merchantSubject;

    private Date expireTime;

    @Length(max = 500, message = "remark不能超过500个字符")
    private String remark;

    private String extend;

    private String condition;

    private Integer edition;
}
