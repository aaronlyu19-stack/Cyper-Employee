package cn.caijiajia.hbloandeal.bo.configs;

import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import lombok.Getter;
import lombok.Setter;

/**
 * Created by Terry on 2019/8/27.
 */
@Getter
@Setter
public class LendMaintainenceConfig {
    private boolean underMaintainence;
    private TryLendResp.AlertInfo tipInfo;
}
