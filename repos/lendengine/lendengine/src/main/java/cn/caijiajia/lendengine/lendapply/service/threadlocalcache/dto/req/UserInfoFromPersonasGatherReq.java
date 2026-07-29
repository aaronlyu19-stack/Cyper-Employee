package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req;

import cn.caijiajia.lendengine.constant.LendStepEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoFromPersonasGatherReq {

    private String uid;

    private LendStepEnum lendStepEnum;

    private String osType;

}
