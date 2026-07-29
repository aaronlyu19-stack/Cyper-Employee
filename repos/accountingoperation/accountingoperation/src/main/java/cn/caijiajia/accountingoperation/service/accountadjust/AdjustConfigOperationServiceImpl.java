package cn.caijiajia.accountingoperation.service.accountadjust;

import cn.caijiajia.accountingoperation.aspect.enums.AdjustConfigOperationTypeEnum;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustLogResp;
import cn.caijiajia.accountingoperation.common.req.accountadjust.AccountAdjustConfigLogReq;
import cn.caijiajia.accountingoperation.domain.AdjustConfigOperationLog;
import cn.caijiajia.accountingoperation.domain.AdjustConfigOperationLogExample;
import cn.caijiajia.accountingoperation.mapper.AdjustConfigOperationLogMapper;
import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 调账规则配置操作日志相关处理接口实现类
 * create by fuxiaofei
 * at 2021/9/13 11:30 上午
 */
@Service
@Slf4j
public class AdjustConfigOperationServiceImpl implements AdjustConfigOperationService {

    @Autowired
    private AdjustConfigOperationLogMapper adjustConfigOperationLogMapper;

    @Override
    public int save(AdjustConfigOperationLog logDO) {
        return adjustConfigOperationLogMapper.insertSelective(logDO);
    }

    @Override
    public RepayReverseAdjustLogResp query(AccountAdjustConfigLogReq logReq) {
        log.info("【调账规则配置操作日志】查询，入参：{}", logReq);
        AdjustConfigOperationLogExample queryParam = new AdjustConfigOperationLogExample();
        // 设置查询条件
        if (logReq.getOperateTimeStart() != null && logReq.getOperateTimeEnd() != null) {
            queryParam.createCriteria().andOperationTimeBetween(logReq.getOperateTimeStart(), logReq.getOperateTimeEnd());
        }
        if (StringUtils.isNotBlank(logReq.getOperateModule())) {
            queryParam.createCriteria().andOperationModuleEqualTo(logReq.getOperateModule());
        }
        if (StringUtils.isNotBlank(logReq.getOperateType())) {

            queryParam.createCriteria().andOperationTypeEqualTo(logReq.getOperateType());
        }
        if (StringUtils.isNotBlank(logReq.getOperationDepartment())) {
            queryParam.createCriteria().andOperationDepartmentEqualTo(logReq.getOperationDepartment());
        }
        if (StringUtils.isNotBlank(logReq.getOperateUsername())) {
            queryParam.createCriteria().andOperationUserEqualTo(logReq.getOperateUsername());
        }
        if (StringUtils.isNotBlank(logReq.getOperateUid())) {
            queryParam.createCriteria().andOperationUidEqualTo(logReq.getOperateUid());
        }
        if (StringUtils.isNotBlank(logReq.getOperateDetail())) {
            queryParam.createCriteria().andOperationDetailLike(logReq.getOperateDetail());
        }

        queryParam.createCriteria().andStatusEqualTo(AdjustConfigOperationTypeEnum.ENABLE.name());
        // 分页查询
        PageHelper.startPage(logReq.getPageNum(), logReq.getPageSize());
        List<AdjustConfigOperationLog> list = adjustConfigOperationLogMapper.selectByExample(queryParam);
        PageInfo<AdjustConfigOperationLog> pageInfo = PageInfo.of(list);
        // 数据处理
        RepayReverseAdjustLogResp result = new RepayReverseAdjustLogResp();
        List<RepayReverseAdjustLogResp.RepayReverseAdjustLogBo> boList = list.stream().map(x -> {
            RepayReverseAdjustLogResp.RepayReverseAdjustLogBo bo = new RepayReverseAdjustLogResp.RepayReverseAdjustLogBo();
            BeanCopyUtil.copy(x, bo);
            return bo;
        }).collect(Collectors.toList());
        result.setData(boList);
        result.setTotalCount(pageInfo.getTotal());
        result.setTotalPages(pageInfo.getPages());
        return result;
    }
}
