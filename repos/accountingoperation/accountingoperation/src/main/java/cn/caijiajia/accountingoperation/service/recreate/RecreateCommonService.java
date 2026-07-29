package cn.caijiajia.accountingoperation.service.recreate;

import cn.caijiajia.accountingoperation.bo.recreate.RecreateOrderSnapshotExtBo;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2020/03/13 14:09
 */

@Service
public class RecreateCommonService {

    public RecreateOrderSnapshotExtBo getRecreateOrderSnapshotExtBo(String extData){
        if(StringUtils.isBlank(extData)){
            return new RecreateOrderSnapshotExtBo();
        }
        return JSON.parseObject(extData, RecreateOrderSnapshotExtBo.class);
    }
}
