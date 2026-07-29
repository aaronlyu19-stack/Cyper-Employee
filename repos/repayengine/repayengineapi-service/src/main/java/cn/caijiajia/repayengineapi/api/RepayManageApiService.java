package cn.caijiajia.repayengineapi.api;

import cn.caijiajia.repayengine.common.api.vo.RepayRecordVo;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengineapi.bo.RepayRecordBo;
import cn.caijiajia.repayengineapi.repository.dto.TRepayApply;
import cn.caijiajia.repayengineapi.repository.dto.TRepayApplyExample;
import cn.caijiajia.repayengineapi.repository.dto.TRepayApplyStagePlanItem;
import cn.caijiajia.repayengineapi.repository.dto.TRepayApplyStagePlanItemExample;
import cn.caijiajia.repayengineapi.repository.mapper.TRepayApplyMapper;
import cn.caijiajia.repayengineapi.repository.mapper.TRepayApplyStagePlanItemMapper;
import cn.caijiajia.repayengineapi.utils.ConvertUtil;
import cn.caijiajia.repayengineapi.utils.RepayMapping;
import cn.caijiajia.repayengineapi.utils.RepayPagingUtils;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.PagingUtils;
import cn.hutool.core.collection.CollectionUtil;
import cn.sunline.common.StringUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 查询服务
 * @author yude
 */

@Slf4j
@Service
public class RepayManageApiService {

    @Resource
    private TRepayApplyMapper tRepayApplyMapper;

    @Resource
    private TRepayApplyStagePlanItemMapper tRepayApplyStagePlanItemMapper;


    /**
     * 查询还款记录
     *
     * @param repayRecordBo 查询参数
     * @return 还款记录
     */
    public PagingResult<RepayRecordVo> queryRepayRecord(RepayRecordBo repayRecordBo) {
        TRepayApplyExample example = new TRepayApplyExample();
        TRepayApplyExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotBlank(repayRecordBo.getUid())) {
            criteria.andUidEqualTo(repayRecordBo.getUid());
        }

        if (repayRecordBo.getTimeStart() != null && repayRecordBo.getTimeEnd() != null) {
            criteria.andCreatedAtBetween(repayRecordBo.getTimeStart(), repayRecordBo.getTimeEnd());
        }
        if (StringUtils.isNotBlank(repayRecordBo.getStageOrderNo())) {
            List<String> repayApplyNoList = getRepayApplyNosByStageOrderNo(repayRecordBo);
            if (repayApplyNoList != null && !repayApplyNoList.isEmpty()) {
                criteria.andRepayApplyNoIn(repayApplyNoList);
            }
        }
        if (StringUtils.isNotBlank(repayRecordBo.getBizSerial())) {
            criteria.andBizSerialEqualTo(repayRecordBo.getBizSerial());
        }

        if (CollectionUtil.isNotEmpty(repayRecordBo.getRepayStatus())) {
            List<String> statusList = repayRecordBo.getRepayStatus().stream().map(Enum::name).collect(Collectors.toList());
            criteria.andRepayStatusIn(statusList);
        }

        example.setOrderByClause(repayRecordBo.getOrderParam() + " " + repayRecordBo.getOrder());

        PageInfo<TRepayApply> pageInfo = PageHelper.startPage(repayRecordBo.getPageNum(), repayRecordBo.getPageSize())
                .doSelectPageInfo(() -> tRepayApplyMapper.selectByExample(example));
        PagingResult<TRepayApply> pagingResult = RepayPagingUtils.convertToPagingResult(pageInfo);

        List<String> applyNoList = Optional.ofNullable(pagingResult.getRecords()).orElse(Collections.emptyList())
                .stream().map(TRepayApply::getRepayApplyNo).distinct().collect(Collectors.toList());
        Map<String, List<String>> orderNoMap = getOrderNoMap(applyNoList);

        return PagingUtils.typedQueryResult(pagingResult, repayApply -> {
            RepayRecordVo vo = RepayMapping.INSTANCE.convertRepayRecordVo(repayApply);
            Map<String, String> extInfoMap = ConvertUtil.convertExtInfo(repayApply.getExtField());
            vo.setStageOrderNos(orderNoMap.get(repayApply.getRepayApplyNo()));
            vo.setChannelRepaySerial(extInfoMap.get(CommonConst.CHANNEL_REPAY_SERIAL));
            vo.setWriteoffDt(extInfoMap.get(CommonConst.WRITE_OFF_DT));
            return vo;
        });
    }

    /**
     * 根据还款申请流水号查询对应的订单号
     *
     * @param applyNoList 订单号列表
     * @return 订单号列表
     */
    private Map<String, List<String>> getOrderNoMap(List<String> applyNoList) {
        if (CollectionUtil.isEmpty(applyNoList)) {
            return new HashMap<>();
        }
        TRepayApplyStagePlanItemExample example = new TRepayApplyStagePlanItemExample();
        example.createCriteria().andRepayApplyNoIn(applyNoList);
        return tRepayApplyStagePlanItemMapper.selectByExample(example)
                .stream().collect(Collectors.groupingBy(TRepayApplyStagePlanItem::getRepayApplyNo,
                        Collectors.mapping(TRepayApplyStagePlanItem::getStageOrderNo, Collectors.collectingAndThen(
                                Collectors.toCollection(LinkedHashSet::new), ArrayList::new))));
    }

    /**
     * 根据分期订单号查询还款申请流水号
     *
     * @param repayRecordBo 查询参数
     * @return 流水号列表
     */
    private List<String> getRepayApplyNosByStageOrderNo(RepayRecordBo repayRecordBo) {
        TRepayApplyStagePlanItemExample example = new TRepayApplyStagePlanItemExample();
        TRepayApplyStagePlanItemExample.Criteria criteria =
                example.createCriteria().andStageOrderNoEqualTo(repayRecordBo.getStageOrderNo());
        if (repayRecordBo.getTimeStart() != null) {
            criteria.andCreatedAtGreaterThanOrEqualTo(repayRecordBo.getTimeStart());
        }
        if (repayRecordBo.getTimeEnd() != null) {
            criteria.andCreatedAtLessThanOrEqualTo(repayRecordBo.getTimeEnd());
        }
        return tRepayApplyStagePlanItemMapper.selectByExample(example).stream()
                .map(TRepayApplyStagePlanItem::getRepayApplyNo).distinct().collect(Collectors.toList());

    }
}
