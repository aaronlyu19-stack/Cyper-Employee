package cn.caijiajia.fundcore.dockingmigration.bo;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Created by huangshimin on 7/28/23.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RollbackProcessContext {

    /**
     * 资方
     */
    private String bank;

    /**
     * key：bizKey
     * value：bizSerial
     */
    private Map<String, List<String>> bizKeySerialMap;

    /**
     * 节点编号，nodeKey回退是重新执行的地方
     */
    private String nodeKey;

    /**
     * 修改的状态
     */
    private String execStatus = BizFlowStatus.PAUSED.name();

}
