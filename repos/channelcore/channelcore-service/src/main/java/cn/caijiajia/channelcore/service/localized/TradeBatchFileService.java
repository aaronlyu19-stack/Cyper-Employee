package cn.caijiajia.channelcore.service.localized;

import cn.caijiajia.channelcore.enums.TradeBatchProcessStatusEnum;
import org.springframework.stereotype.Service;
import cn.caijiajia.channelcore.dal.mybatis.dao.TradeBatchFileMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;

import java.util.Date;

@Service
public class TradeBatchFileService extends BaseLocalService<TradeBatchFileMapper, TradeBatchFile>{


    public void updatebatchFileById(Long id,String processStatus){
        //持久化更新
        TradeBatchFile updatebatchFile = new TradeBatchFile();
        updatebatchFile.setId(id);
        updatebatchFile.setUpdatedAt(new Date());
        updatebatchFile.setProcessStatus(processStatus);
        super.updateByPrimaryKeySelective(updatebatchFile);
    }

}
