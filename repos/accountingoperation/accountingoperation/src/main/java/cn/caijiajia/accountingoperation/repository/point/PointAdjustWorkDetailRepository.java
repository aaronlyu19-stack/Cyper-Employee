package cn.caijiajia.accountingoperation.repository.point;

import cn.caijiajia.accountingoperation.constant.point.PointAdjustDetailStatus;
import cn.caijiajia.accountingoperation.domain.PointAdjustWorkDetail;
import cn.caijiajia.accountingoperation.domain.PointAdjustWorkDetailExample;
import cn.caijiajia.accountingoperation.mapper.PointAdjustWorkDetailMapper;
import cn.caijiajia.pointcore.constans.TransResultStatus;
import cn.caijiajia.pointcore.resp.TransResultResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-10-09 6:07 下午
 */

@Service
@Slf4j
public class PointAdjustWorkDetailRepository {

    @Autowired
    private PointAdjustWorkDetailMapper pointAdjustWorkDetailMapper;

    public List<PointAdjustWorkDetail> getPointAdjustWorkList(String workOrderNo) {
        return getPointAdjustWorkList(workOrderNo, null);
    }

    public List<PointAdjustWorkDetail> getPointAdjustWorkList(String workOrderNo, PointAdjustDetailStatus pointAdjustDetailStatus) {
        PointAdjustWorkDetailExample example = new PointAdjustWorkDetailExample();
        PointAdjustWorkDetailExample.Criteria criteria = example.createCriteria();
        criteria.andWorkOrderNoEqualTo(workOrderNo);
        if (Objects.nonNull(pointAdjustDetailStatus)) {
            criteria.andStatusEqualTo(pointAdjustDetailStatus.getValue());
        }
        return pointAdjustWorkDetailMapper.selectByExample(example);
    }

    public int countPointAdjustWork(String workOrderNo) {
        PointAdjustWorkDetailExample example = new PointAdjustWorkDetailExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        return pointAdjustWorkDetailMapper.countByExample(example);
    }

    public void save(List<PointAdjustWorkDetail> pointAdjustWorkDetails) {
        pointAdjustWorkDetailMapper.saveBatch(pointAdjustWorkDetails);
    }

    public List<PointAdjustWorkDetail> adjustQueryDetail(String workOrderNo) {
        PointAdjustWorkDetailExample example = new PointAdjustWorkDetailExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        return pointAdjustWorkDetailMapper.selectByExample(example);
    }

    public int updateNameById(Long id, String name) {
        PointAdjustWorkDetail record = new PointAdjustWorkDetail();
        record.setId(id);
        record.setName(name);
        return pointAdjustWorkDetailMapper.updateByPrimaryKeySelective(record);
    }

    public int updateStatus(String workOrderNo, PointAdjustDetailStatus whereStatus, PointAdjustDetailStatus updateStatus) {
        PointAdjustWorkDetail record = new PointAdjustWorkDetail();
        record.setStatus(updateStatus.getValue());
        PointAdjustWorkDetailExample example = new PointAdjustWorkDetailExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo).andStatusEqualTo(whereStatus.getValue());
        return pointAdjustWorkDetailMapper.updateByExampleSelective(record, example);
    }

    private int updatePointAdjustWorkDetail(PointAdjustWorkDetail pointAdjustWorkDetail,
                                            PointAdjustDetailStatus updateStatus,
                                            String code, String msg) {
        PointAdjustWorkDetail record = new PointAdjustWorkDetail();
        record.setStatus(updateStatus.getValue());
        record.setErrorCode(code);
        record.setErrorMsg(msg);
        record.setVersion(pointAdjustWorkDetail.getVersion() + 1);

        PointAdjustWorkDetailExample example = new PointAdjustWorkDetailExample();
        example.createCriteria()
                .andIdEqualTo(pointAdjustWorkDetail.getId())
                .andStatusEqualTo(pointAdjustWorkDetail.getStatus())
                .andVersionEqualTo(pointAdjustWorkDetail.getVersion());
        return pointAdjustWorkDetailMapper.updateByExampleSelective(record, example);
    }

    /**
     * 更新明细表状态
     *
     * @param pointAdjustWorkDetail
     * @param transResultResp
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public int updateDetailStatus(PointAdjustWorkDetail pointAdjustWorkDetail,
                                  TransResultResp transResultResp) {
        String code = Objects.isNull(transResultResp.getCode()) ? "" : String.valueOf(transResultResp.getCode());
        String msg = transResultResp.getMessage();
        PointAdjustDetailStatus pointAdjustDetailStatus = PointAdjustDetailStatus.FAIL;
        if (TransResultStatus.SUCCESS.equals(transResultResp.getStatus())) {
            pointAdjustDetailStatus = PointAdjustDetailStatus.SUCCESS;
        }
        return updatePointAdjustWorkDetail(pointAdjustWorkDetail, pointAdjustDetailStatus,
                code, msg);
//        Checker.checkAndThrowException(flag != 1, "更新明细表失败");
    }


}
