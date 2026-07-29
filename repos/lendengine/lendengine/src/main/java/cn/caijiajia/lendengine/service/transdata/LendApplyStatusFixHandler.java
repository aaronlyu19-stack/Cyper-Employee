package cn.caijiajia.lendengine.service.transdata;

import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.bo.TempTransData;
import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.domain.TLendApplyExample;
import cn.caijiajia.lendengine.mapper.TLendApplyMapper;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.tradecommon.dataloader.dto.DataLoaderContext;
import cn.caijiajia.tradecommon.dataloader.handler.IDataLoaderHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author handian
 * @Date 2022/8/12 17:46
 * @Description:
 */
@Service
@Slf4j
public class LendApplyStatusFixHandler implements IDataLoaderHandler<TempTransData> {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private TLendApplyMapper tLendApplyMapper;

    @Autowired
    private DataLoaderHelper dataLoaderHelper;

    @Override
    public ModelMapper getModelMapper() {
        return modelMapper;
    }

    @Override
    public void handleDatas(DataLoaderContext<TempTransData> context) {
        List<TempTransData> dataList = context.getDataList();
        if (CollectionUtils.isEmpty(dataList)) {
            return;
        }
        TLendApply lendApply = new TLendApply();
        lendApply.setApplyStatus(LendApplyStatus.rejected.name());
        lendApply.setStatusDesc("风控审核拒绝");
        lendApply.setUpdateBy(LEConstants.SYSTEM);
        TLendApplyExample example = new TLendApplyExample();
        log.info("fix start");
        for (TempTransData data : dataList) {
            example.clear();
            example.createCriteria().andOrderNoEqualTo(data.getOrderNo());
            tLendApplyMapper.updateByExampleSelective(lendApply, example);
        }
        dataLoaderHelper.deleteFixOrdersTemp0708ById(dataList);
    }
}
