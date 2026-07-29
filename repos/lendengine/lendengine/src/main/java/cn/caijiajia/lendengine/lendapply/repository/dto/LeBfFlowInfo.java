package cn.caijiajia.lendengine.lendapply.repository.dto;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author limingliang
 */
@Data
public class LeBfFlowInfo {

    @NotNull(message = "bizKey 不能为空")
    private String bizKey;

    @NotNull(message = "bizSerial 不能为空")
    private String bizSerial;

    @NotNull(message = "execStatus 不能为空")
    private BizFlowStatus execStatus;
}
