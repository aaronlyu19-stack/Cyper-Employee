package cn.caijiajia.payment.repository.dto;

import java.util.List;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Created by zengxiaojie on 2019/6/19.
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryBizCodeConfigReq extends BasePagingDef {

    /**
     * 业务编码
     */
    private String bizCode;

    /**
     * 业务编码名称
     */
    private String bizName;

    /**
     * 业务编码
     */
    private List<String> bizCodeList;

    /**
     * 业务类型
     */
    private List<BizTypeEnum> bizTypeEnums;

    /**
     * 支付渠道
     */
    private ThirdPartyChannel thirdPartyChannel;

    private boolean haveSnapshotFlag;

    private Boolean enable;
}
