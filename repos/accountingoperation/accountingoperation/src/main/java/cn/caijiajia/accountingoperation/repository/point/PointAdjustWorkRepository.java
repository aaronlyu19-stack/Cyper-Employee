package cn.caijiajia.accountingoperation.repository.point;

import cn.caijiajia.accountingoperation.bo.point.AdjustQueryBo;
import cn.caijiajia.accountingoperation.bo.point.StartWorkOrderBo;
import cn.caijiajia.accountingoperation.bo.reserverepay.ExtendBo;
import cn.caijiajia.accountingoperation.common.resp.point.AdjustQueryResultBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.resp.point.AdjustQueryResp;
import cn.caijiajia.accountingoperation.domain.PointAdjustWork;
import cn.caijiajia.accountingoperation.domain.PointAdjustWorkDetail;
import cn.caijiajia.accountingoperation.domain.PointAdjustWorkExample;
import cn.caijiajia.accountingoperation.mapper.PointAdjustWorkMapper;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-10-09 6:07 下午
 */

@Service
@Slf4j
public class PointAdjustWorkRepository {

    @Autowired
    private PointAdjustWorkMapper pointAdjustWorkMapper;
    @Autowired
    private ModelMapper modelMapper;

    public List<PointAdjustWork> getPointAdjustWorkList(String workOrderNo) {
        return getPointAdjustWorkList(workOrderNo, null, null);
    }

    public List<PointAdjustWork> getPointAdjustWorkList(String workOrderNo, WorkOrderStatusEnum workOrderStatusEnum, Integer limit) {
        PointAdjustWorkExample example = new PointAdjustWorkExample();
        PointAdjustWorkExample.Criteria criteria = example.createCriteria();
        if(StringUtils.isNotBlank(workOrderNo)){
            criteria.andWorkOrderNoEqualTo(workOrderNo);
        }
        if(Objects.nonNull(workOrderStatusEnum)){
            criteria.andStatusEqualTo(workOrderStatusEnum.getBizName());
        }
        if(Objects.nonNull(limit)){
            example.setOrderByClause(" id desc limit " + limit);
        }
        return pointAdjustWorkMapper.selectByExample(example);
    }


    public PointAdjustWork queryWorkOrderByWorkOrderNo(String workOrderNo) {
        List<PointAdjustWork> pointAdjustWorkList = getPointAdjustWorkList(workOrderNo);
        if(CollectionUtils.isNotEmpty(pointAdjustWorkList)){
            return pointAdjustWorkList.get(0);
        }
        return null;
    }


    public int countPointAdjustWork(String workOrderNo) {
        PointAdjustWorkExample example = new PointAdjustWorkExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        return pointAdjustWorkMapper.countByExample(example);
    }


    public void save(PointAdjustWork record) {
        pointAdjustWorkMapper.insertSelective(record);
    }

    public void updateRecord(String taskNo, PointAdjustWork pointAdjustWork, WorkOrderStatusEnum workOrderStatusEnum) {
        PointAdjustWork record = new PointAdjustWork();
        record.setTaskNo(taskNo);
        record.setStatus(workOrderStatusEnum.getBizName());
        PointAdjustWorkExample example = new PointAdjustWorkExample();
        example.createCriteria().andWorkOrderNoEqualTo(pointAdjustWork.getWorkOrderNo());
        pointAdjustWorkMapper.updateByExampleSelective(record, example);
    }

    public void updateRecordByBpm(PointAdjustWork pointAdjustWork, String auditor, String rejectReason, WorkOrderStatusEnum workOrderStatusEnum) {
        PointAdjustWork record = new PointAdjustWork();
        record.setStatus(workOrderStatusEnum.getBizName());
        record.setRejectReason(rejectReason);
        record.setAuditorDate(new Date());
        record.setAuditorName(auditor);
        record.setVersion(pointAdjustWork.getVersion() + 1);
        PointAdjustWorkExample example = new PointAdjustWorkExample();
        example.createCriteria().andWorkOrderNoEqualTo(pointAdjustWork.getWorkOrderNo()).andVersionEqualTo(pointAdjustWork.getVersion());
        pointAdjustWorkMapper.updateByExampleSelective(record, example);
    }

    public void updateByStatus(PointAdjustWork pointAdjustWork, WorkOrderStatusEnum workOrderStatusEnum){
        PointAdjustWork record = new PointAdjustWork();
        record.setVersion(pointAdjustWork.getVersion() + 1);
        record.setStatus(workOrderStatusEnum.getBizName());

        PointAdjustWorkExample example = new PointAdjustWorkExample();
        example.createCriteria().andWorkOrderNoEqualTo(pointAdjustWork.getWorkOrderNo())
                .andVersionEqualTo(pointAdjustWork.getVersion());
        pointAdjustWorkMapper.updateByExampleSelective(record, example);
    }

    public PointAdjustWork buildPointAdjustWork(StartWorkOrderBo startWorkOrderBo, List<PointAdjustWorkDetail> pointAdjustWorkDetails) {
        int sum = pointAdjustWorkDetails.stream().mapToInt(PointAdjustWorkDetail::getPoint).sum();
        PointAdjustWork record = new PointAdjustWork();
        record.setWorkOrderNo(startWorkOrderBo.getWorkOrderNo());
        record.setTaskNo("");
        record.setActivityCode(startWorkOrderBo.getActivityCode());
        record.setAdjustNum(pointAdjustWorkDetails.size());
        record.setAdjustPoint(sum);
        record.setAdjustDirection(startWorkOrderBo.getAdjustDirection());
        record.setAdjustReason(startWorkOrderBo.getAdjustReason());
        // 扩展字段处理
        if(CollectionUtils.isNotEmpty(startWorkOrderBo.getAnnexPaths())){
            record.setExtend(JSON.toJSONString(buildExtendBo(startWorkOrderBo)));
        }
        record.setOperatorDate(new Date());
        record.setOperatorId(ParameterThreadLocal.getUid());
        record.setOperatorName(ParameterThreadLocal.getName());
        record.setStatus(WorkOrderStatusEnum.PENDING.getBizName());
        return record;
    }

    /**
     * 附件地址参数组装
     *
     * @return
     */
    public ExtendBo buildExtendBo(StartWorkOrderBo startWorkOrderBo) {
        ExtendBo extendBo = new ExtendBo();
        extendBo.setAnnexPath(startWorkOrderBo.getAnnexPaths());
        return extendBo;
    }


    public AdjustQueryResultBo getAdjustQuery(AdjustQueryBo adjustQueryBo) {
        String orderBy = " id desc ";
        PageHelper.startPage(adjustQueryBo.getPageNum(), adjustQueryBo.getPageSize(), orderBy);

        PointAdjustWorkExample pointAdjustWorkExample = new PointAdjustWorkExample();
        PointAdjustWorkExample.Criteria criteria = pointAdjustWorkExample.createCriteria();
        criteria.andOperatorDateGreaterThanOrEqualTo(adjustQueryBo.getOperatorDateStart());
        criteria.andOperatorDateLessThanOrEqualTo(adjustQueryBo.getOperatorDateEnd());

        if (StringUtils.isNotBlank(adjustQueryBo.getOperatorName())) {
            criteria.andOperatorNameEqualTo(adjustQueryBo.getOperatorName());
        }
        if (StringUtils.isNotBlank(adjustQueryBo.getTaskNo())) {
            criteria.andTaskNoEqualTo(adjustQueryBo.getTaskNo());
        }
        if (CollectionUtils.isNotEmpty(adjustQueryBo.getTaskStatus())) {
            criteria.andStatusIn(adjustQueryBo.getTaskStatus());
        }

        Page<PointAdjustWork> listPage = (Page<PointAdjustWork>) pointAdjustWorkMapper.selectByExample(pointAdjustWorkExample);
        AdjustQueryResultBo pageResultBo = new AdjustQueryResultBo(listPage.getTotal(), ConvertUtils.convertByMapper(listPage.getResult(), AdjustQueryResp.class, modelMapper));
        List<AdjustQueryResp> rows = pageResultBo.getRows();
        if(CollectionUtils.isNotEmpty(rows)){
            for (AdjustQueryResp adjustQueryResp: rows) {
                // 活动名称
                adjustQueryResp.setActivityName(adjustQueryResp.getActivityCode());
                if(StringUtils.isNotBlank(adjustQueryResp.getAdjustDirection())){
                    adjustQueryResp.setAdjustDirection(AccountAdjustOrderDirectionEnum.valueOf(adjustQueryResp.getAdjustDirection()).getDesc());
                }
            }
        }
        return pageResultBo;
    }

}
