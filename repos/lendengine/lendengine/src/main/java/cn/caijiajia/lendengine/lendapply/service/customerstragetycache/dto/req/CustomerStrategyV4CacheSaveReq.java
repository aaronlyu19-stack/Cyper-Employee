package cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.req;

import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author limingliang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerStrategyV4CacheSaveReq {

    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    @NotBlank(message = "uid 不能为空")
    private String uid;

    @NotNull(message = "bizType 不能为空")
    private BizTypeCode bizType;

    @NotNull(message = "commonResp 不能为空")
    private CommonResp commonResp;

    @NotNull(message = "借款类型不能为空")
    private LendTypeCode lendType;
}
