package cn.sunline.cls.base.facility.manager.joint;

import cn.sunline.cls.base.facility.context.JointContext;
import cn.sunline.yer.dictionary.enums.AdjustType;

import java.util.List;


public interface IJointManager {


    /**
     * 子借据拆分
     * @param jointContext 子借据拆分
     */
    void jointLoanSplit(JointContext jointContext);

    List<AdjustType> supportAdjustTypes();
}
