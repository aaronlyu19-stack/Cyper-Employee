package cn.sunline.cls.base.facility.manager.joint;

import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.sunline.yer.dictionary.enums.AdjustType;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * jointManager工厂类
 */
@Component
public class JointManagerFactory {

    private static final Map<AdjustType, IJointManager> PROCESSOR = new HashMap<>();
    @Autowired
    private Map<String, IJointManager> jointManagerMap;

    @PostConstruct
    public void start() {
        if (MapUtils.isEmpty(jointManagerMap)) {
            return;
        }
        jointManagerMap.forEach((key, value) -> {
            List<AdjustType> adjustTypes = value.supportAdjustTypes();
            adjustTypes.forEach(adjustType -> PROCESSOR.put(adjustType, value));
        });
    }

    /**
     * 获取jointManager
     *
     * @param adjustType 调账类型
     * @return jointManager实现类
     */
    public static IJointManager getJointManager(AdjustType adjustType) {
        IJointManager iJointManager = PROCESSOR.get(adjustType);
        ExceptionUtils.checkNotNull(iJointManager, "unSupport adjustType!");
        return iJointManager;
    }
}
