package cn.caijiajia.customercenter.base.req.customer;

import cn.caijiajia.customercenter.base.enums.CertificateType;
import cn.caijiajia.customercenter.base.enums.CustomerInfoType;
import com.google.common.collect.ImmutableSet;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

/**
 * 客户批量查询请求
 *
 * @author 付晓飞
 * @date 2024/10/21 14:41
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerBatchQueryReq {

    /**
     * 默认查询信息类别列表，只查询主信息
     */
    public static final Set<CustomerInfoType> defaultQueryInfoTypeSet = ImmutableSet.of(CustomerInfoType.MAIN_INFO);

    /**
     * 客户ID
     */
    @ApiModelProperty("客户号")
    private List<String> customerNos;

    /**
     * 用户ID
     */
    @ApiModelProperty("uid")
    private List<String> uids;

    /**
     * 证件类型，身份证、护照
     */
    @ApiModelProperty("客户证件类型")
    private CertificateType certificateType = CertificateType.ID_CARD;

    /**
     * 证件号码，身份证号码
     */
    @ApiModelProperty("客户证件号码")
    private List<String> certificateNos;

    /**
     * 手机号
     */
    @ApiModelProperty("手机号")
    private List<String> mobiles;
//
//    /**
//     * 查询所有状态
//     */
//    @ApiModelProperty("查询所有状态")
//    private boolean allStatus;

    /**
     * 查询信息类别列表
     */
    @ApiModelProperty("查询信息类别列表")
    private Set<CustomerInfoType> customerInfoTypeSet = defaultQueryInfoTypeSet;

}
