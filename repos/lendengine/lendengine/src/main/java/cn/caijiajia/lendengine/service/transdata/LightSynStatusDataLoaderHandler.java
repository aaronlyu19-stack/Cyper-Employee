package cn.caijiajia.lendengine.service.transdata;

import cn.caijiajia.lendengine.bo.TempTransData;
import cn.caijiajia.lendengine.service.job.FixLightStatusSynJob;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.tradecommon.dataloader.handler.IDataLoaderHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Auther: handian
 * @Date: 2021/8/19 2:15 下午
 * @Description:
 */
@Service
@Slf4j
/**轻资产超放数据修复，批量
 *
 * 调用入口
 * @see cn.caijiajia.tradecommon.dataloader.service.DataLoaderService#execute(ShardingContext, String)
 */
public class LightSynStatusDataLoaderHandler implements IDataLoaderHandler<TempTransData> {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private FixLightStatusSynJob fixLightStatusSynJob;

    @Autowired
    private DataLoaderHelper dataLoaderHelper;

    @Override
    public void handle(List<TempTransData> tempTransData) {
        log.info("轻资产超放批量处理start");
        if (CollectionUtils.isNotEmpty(tempTransData)) {
            //方便统计
            fixLightStatusSynJob.execute(tempTransData.stream().map(TempTransData::getOrderNo).collect(Collectors.joining(",")));
            dataLoaderHelper.deleteFixOrdersTemp0708ById(tempTransData);
        }
        log.info("轻资产超放批量处理end");
    }

    @Override
    public ModelMapper getModelMapper() {
        return modelMapper;
    }


}
