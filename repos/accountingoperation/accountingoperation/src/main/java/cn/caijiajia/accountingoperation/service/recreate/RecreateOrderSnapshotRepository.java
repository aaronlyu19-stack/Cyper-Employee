package cn.caijiajia.accountingoperation.service.recreate;

import cn.caijiajia.accountingoperation.common.req.RecreateOrderWorkOrderDetailReq;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshotExample;
import cn.caijiajia.accountingoperation.mapper.RecreateOrderSnapshotMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class RecreateOrderSnapshotRepository {
	@Autowired
	private RecreateOrderSnapshotMapper recreateOrderSnapshotMapper;

	public List<RecreateOrderSnapshot> queryWith(RecreateOrderWorkOrderDetailReq recreateOrderWorkOrderDetailReq) {
		List<RecreateOrderSnapshot> recreateOrderSnapshots = null;
		RecreateOrderSnapshotExample example = new RecreateOrderSnapshotExample();
		example.createCriteria().andDockingOrderNoEqualTo(recreateOrderWorkOrderDetailReq.getOrderNo())
				.andDockingAssetIdEqualTo(recreateOrderWorkOrderDetailReq.getAssetId());
		recreateOrderSnapshots = recreateOrderSnapshotMapper.selectByExample(example);
		return recreateOrderSnapshots;
	}

	public List<RecreateOrderSnapshot> queryWithRecreateNo(String recreateNo) {
		RecreateOrderSnapshotExample example = new RecreateOrderSnapshotExample();
		example.createCriteria().andRecreateNoEqualTo(recreateNo);
		return recreateOrderSnapshotMapper.selectByExample(example);
	}

	public int updateRecreateOrderSnapshotById(RecreateOrderSnapshot record){
		return recreateOrderSnapshotMapper.updateByPrimaryKeySelective(record);
	}
}
