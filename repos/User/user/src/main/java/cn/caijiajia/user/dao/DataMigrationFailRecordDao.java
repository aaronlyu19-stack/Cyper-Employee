package cn.caijiajia.user.dao;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.user.domain.DataMigrationFailRecord;
import cn.caijiajia.user.mapper.DataMigrationFailRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * DataMigrationFailRecordDao
 */
@Repository
public class DataMigrationFailRecordDao {
	@Autowired
	private DataMigrationFailRecordMapper dataMigrationFailRecordMapper;

	/**
	 * 保存迁移过程中失败的数据
	 *
	 * @param dataMigrationFailRecord dataMigrationFailRecord
	 */
	public void save(DataMigrationFailRecord dataMigrationFailRecord) {
		dataMigrationFailRecordMapper.save(dataMigrationFailRecord);
	}

	/**
	 * 查询id小于某值的所有数据
	 *
	 * @param endId endId
	 * @param jobNameAndTableName jobNameAndTableName
	 * @param limit limit
	 * @return DataMigrationFailRecord
	 */
	public List<DataMigrationFailRecord> getALL(Integer endId, String jobNameAndTableName, Integer limit) {
		Condition<DataMigrationFailRecord> condition = new Condition<>(DataMigrationFailRecord.class);
		condition.and().andEqual(DataMigrationFailRecord::getJobNameAndTableName, jobNameAndTableName).andLessThanEqual(DataMigrationFailRecord::getId, endId);
		return dataMigrationFailRecordMapper.findAllByConditionHints(condition, new Hints<>().limit(limit));
	}

	/**
	 * 根据主键删除数据
	 *
	 * @param id id
	 */
	public void deleteById(Long id) {
		dataMigrationFailRecordMapper.deleteByPrimaryKey(id);
	}


}
