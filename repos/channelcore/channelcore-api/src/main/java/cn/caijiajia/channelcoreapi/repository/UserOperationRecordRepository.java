package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.repository.mapper.UserOperationRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.UserOperationRecord;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

/**
 * 操作用户记录
 *
 * @author wangtaotao
 * @date 2025/2/18 17:08
 */
@Repository
public class UserOperationRecordRepository extends BaseRepository {

    @Autowired
    private UserOperationRecordMapper userOperationRecordMapper;


    /**
     * 保存操作用户记录
     *
     * @param userOperationRecord 操作用户记录
     */
    public void save(UserOperationRecord userOperationRecord) {
        super.apply(() -> {
            userOperationRecord.setMessage(StringUtils.substring(userOperationRecord.getMessage(), 0, 2000));
            userOperationRecord.setCreatedAt(LocalDateTime.now());
            userOperationRecord.setUpdatedAt(LocalDateTime.now());
            final int num = userOperationRecordMapper.save(userOperationRecord);
            ValidateUtil.checkArgument(num == 1, "保存操作用户记录失败");
        });
    }

    /**
     * 更新操作用户记录
     *
     * @param userOperationRecord 操作用户记录
     */
    public void update(UserOperationRecord userOperationRecord) {
        super.apply(() -> {
            userOperationRecord.setMessage(StringUtils.substring(userOperationRecord.getMessage(), 0, 2000));
            userOperationRecord.setUpdatedAt(LocalDateTime.now());
            final int row = userOperationRecordMapper.updateByPrimaryKey(userOperationRecord);
            ValidateUtil.checkArgument(row > 0, "更新操作用户记录失败");
        });
    }
}
