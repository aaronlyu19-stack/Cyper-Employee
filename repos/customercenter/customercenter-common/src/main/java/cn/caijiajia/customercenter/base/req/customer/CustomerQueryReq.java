package cn.caijiajia.customercenter.base.req.customer;

import cn.caijiajia.customercenter.base.enums.CertificateType;
import cn.caijiajia.customercenter.base.enums.CustomerInfoType;
import com.google.common.collect.ImmutableSet;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * 客户信息查询请求
 *      可以通过设置 customerInfoTypeList 查询不同的用户信息；
 *      查询的数据参考 {@link CustomerInfoType} 描述
 *      customerNo/uid/(certificateType+certificateNo) 三个参数可以只传一个
 *      查询客户信息优先级：customerNo > uid > certificateType+certificateNo
 *
 * @author 付晓飞
 * @date 2024/5/15 7:43 下午
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerQueryReq {

    /**
     * 默认查询信息类别列表，只查询主信息
     */
    public static final Set<CustomerInfoType> defaultQueryInfoTypeSet = ImmutableSet.of(CustomerInfoType.MAIN_INFO);

    /**
     * 客户ID
     */
    @ApiModelProperty("客户号")
    private String customerNo;

    /**
     * 用户ID
     */
    @ApiModelProperty("uid")
    private String uid;

    /**
     * 渠道
     */
    @ApiModelProperty("渠道")
    private String channel;

    /**
     * 证件类型，身份证、护照
     */
    @ApiModelProperty("客户证件类型")
    private CertificateType certificateType = CertificateType.ID_CARD;

    /**
     * 证件号码，身份证号码
     */
    @ApiModelProperty("客户证件号码")
    private String certificateNo;

    /**
     * 查询信息类别列表
     */
    @ApiModelProperty("查询信息类别列表")
    private Set<CustomerInfoType> customerInfoTypeSet = defaultQueryInfoTypeSet;

}
