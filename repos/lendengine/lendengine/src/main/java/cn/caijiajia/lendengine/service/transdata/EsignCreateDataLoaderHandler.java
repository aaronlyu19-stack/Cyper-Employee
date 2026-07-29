package cn.caijiajia.lendengine.service.transdata;

import cn.caijiajia.lendengine.bo.TempTransData;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.ProductContractSceneEnum;
import cn.caijiajia.lendengine.service.esign.IEsignService;
import cn.caijiajia.tradecommon.dataloader.handler.IDataLoaderHandler;
import com.google.common.util.concurrent.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import cn.caijiajia.tradecommon.dataloader.job.DataLoaderJob;

/**
 * @author handian
 * @Date 2022/1/18 11:11
 * @Description:
 */
@Service
@Slf4j
public class EsignCreateDataLoaderHandler implements IDataLoaderHandler<TempTransData> {

    private static final RateLimiter rateLimiter = RateLimiter.create(5);
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private IEsignService esignService;
    @Autowired
    private DataLoaderHelper dataLoaderHelper;
    @Autowired
    private Configs configs;

    @Override
    public ModelMapper getModelMapper() {
        return modelMapper;
    }

    /**
     * 手动调用入口：{@link DataLoaderJob#execute(java.lang.String)}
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
                        if (StringUtils.contains(configs.getCreditAgreementConfig().getProductScenes(), ProductContractSceneEnum.LEND_PRODUCT.name())) {
                            esignService.doProductContract(data.getOrderNo());
                        }
                        if (StringUtils.contains(configs.getCreditAgreementConfig().getProductScenes(), ProductContractSceneEnum.CREDIT_PRODUCT.name())) {
                            esignService.doProductCreditContract(data.getOrderNo());
                        }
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
