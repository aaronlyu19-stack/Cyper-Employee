package cn.caijiajia.channelcore.components.common.handle.service;


import cn.caijiajia.channelcore.components.common.handle.item.CollectionFieldHandleVo;
import cn.caijiajia.channelcore.constants.channelfront.FiledHandleTypeEnum;
import com.google.common.base.Joiner;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 集合相关字段映射
 *
 * @author wangtaotao
 */
@Service
public class CollectionFieldHandleServiceImpl implements IFieldHandleService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.COLLECTION.name();
    }

    /**
     * 日期转毫秒
     *
     * @param handleVo handleVo
     * @return String
     */
    public String listToString(CollectionFieldHandleVo handleVo) {
        final List list = handleVo.getList();
        if (CollectionUtils.isNotEmpty(list)) {
            return Joiner.on(",").join(list);
        }
        return null;
    }

}
