package cn.caijiajia.fundcore.job.flow;

import cn.caijiajia.fundcore.configuration.Configs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 重试job需要拉起的业务流key配置
 * <p>
 * Created by huangshimin on 7/15/23.
 */
@Service
public class BizFlowJobBsKeyService {

    @Autowired
    private Configs configs;

    /**
     * 获取业务流的bizKey，包含了1.5新版本的
     *
     * @param bank
     * @return
     */
    public List<String> queryBizFlowBizKey(String bank) {
        List<String> bizKeyList = configs.getBizFlowJobBsKey().get(bank);

        return fillBizSystemKey(bizKeyList);
    }


    /**
     * 获取非业务相关的业务流key
     *
     * @param bank
     * @return
     */
    public List<String> queryNonBusinessBizFlowBizKey(String bank) {
        List<String> bizKeyList = configs.getNonBusinessFlowConf().get(bank);

        return fillBizSystemKey(bizKeyList);
    }

    /**
     * 特殊的业务流key
     *
     * @param bank
     * @return
     */
    public List<String> getSpecificBizFlowJobBsKey(String bank) {
        List<String> bizKeyList = configs.getSpecificBizFlowJobBsKey().get(bank);

        return fillBizSystemKey(bizKeyList);
    }

    private List<String> fillBizSystemKey(List<String> bizKeyList) {
        Map<String, String> bizFlowGrayConfMap = configs.getBizFlowGrayConf().get("bizKeyMapConf");
        for (Map.Entry<String, String> entry : bizFlowGrayConfMap.entrySet()) {
            if (bizKeyList.contains(entry.getKey())) {
                bizKeyList.add(entry.getValue());
            }

        }

        return bizKeyList;
    }
}
