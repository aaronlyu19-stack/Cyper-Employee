package cn.caijiajia.lendengine.service.transdata;

import cn.caijiajia.lendengine.bo.TempTransData;
import cn.caijiajia.lendengine.mapper.TLendRecordMapper;
import cn.caijiajia.tradecommon.dataloader.handler.IDataLoaderHandler;
import cn.caijiajia.tradecommon.dataloader.job.DataLoaderJob;
import com.google.common.util.concurrent.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 借款轮询记录表清理
 *
 * @author 付晓飞
 * @date 2024/1/3 3:06 下午
 */
@Service
@Slf4j
public class LendRecordClearDataLoaderHandler implements IDataLoaderHandler<TempTransData> {

    private static final RateLimiter rateLimiter = RateLimiter.create(1);
    @Autowired
    private TLendRecordMapper tLendRecordMapper;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private DataLoaderHelper dataLoaderHelper;

    @Override
    public ModelMapper getModelMapper() {
        return modelMapper;
    }

    /**
     * 手动调用入口：{@link DataLoaderJob#execute(String)}
     *
     * @param list
     */
    @Override
    public void handle(List<TempTransData> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        long start = System.currentTimeMillis();
        for (TempTransData data : list) {
            while (true) {
                if (rateLimiter.tryAcquire()) {
                    try {
                        tLendRecordMapper.deleteByPrimaryKey(Long.valueOf(data.getOrderNo()));
                    } catch (Exception e) {
                        //test
                        log.info("处理失败", e);
                    }
                    break;
                }
            }
        }
        dataLoaderHelper.deleteFixOrdersTemp0708ById(list);
        log.info("单批次处理耗时(ms):" + (System.currentTimeMillis() - start));
    }

}
