package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.mapper.BatchFixDataMapper;
import lombok.experimental.Delegate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author yinjiaqi
 * @Date 2019/12/22 17:09
 */
@Component
public class BatchFixDataService {

    @Delegate
    @Autowired
    private BatchFixDataMapper batchFixDataMapper;

}
