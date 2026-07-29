package cn.caijiajia.lendengine.lendapply.bizflow.dto.output;

import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;

/**
 * @author limingliang
 */
public interface ICommonLendApplyOutputStatusSetter {

    void setApplyStatus(LendApplyStatus applyStatus);

    void setApplyStatusDesc(String applyStatusDesc);

    void setRecordStatus(LendStatus recordStatus);

    void setRecordStatusDesc(String recordStatusDesc);
}
