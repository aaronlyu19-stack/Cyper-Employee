package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req;

import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageOrderAdaptInfoGatherReq {

    @NotNull(message = "uid 不能为空")
    private String uid;

    @NotNull(message = "stageOrderNo 不能为空")
    private String stageOrderNo;

    @NotNull(message = "userAccType 不能为空")
    private UserAccTypeCode userAccType;

    @NotNull(message = "bank 不能为空")
    private String bank;
}
