package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.repository.mapper.CardOperationRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.CardOperationRecord;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * @author 黄士民
 * @date 2025/2/18 17:08
 */
@Repository
public class CardOperationRecordRepository extends BaseRepository {

    @Autowired
    private CardOperationRecordMapper cardOperationRecordMapper;


    /**
     * 保存操作卡记录
     *
     * @param cardOperationRecord 操作卡记录
     */
    public void save(CardOperationRecord cardOperationRecord) {
        super.apply(() -> {
            final int num = cardOperationRecordMapper.save(cardOperationRecord);
            ValidateUtil.checkArgument(num == 1, "保存操作卡记录失败");
        });
    }
}
