package cn.caijiajia.accountingoperation.repository.impl;

import cn.caijiajia.accountingoperation.common.bo.kuaiyu.ManualFeeInfo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.ManualDeductionQueryInput;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.domain.ManualDeductionFlow;
import cn.caijiajia.accountingoperation.domain.ManualDeductionFlowExample;
import cn.caijiajia.accountingoperation.domain.TManualFeeInfo;
import cn.caijiajia.accountingoperation.domain.TManualFeeInfoExample;
import cn.caijiajia.accountingoperation.mapper.ManualDeductionFlowMapper;
import cn.caijiajia.accountingoperation.mapper.TManualFeeInfoMapper;
import cn.caijiajia.accountingoperation.repository.IManualDeductionFlowRepository;
import cn.caijiajia.accountingoperation.util.AccountingOperationUtil;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

@Repository("manualDeductionFlowRepository")
@Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
public class ManualDeductionFlowRepository implements IManualDeductionFlowRepository {

    @Autowired
    private ManualDeductionFlowMapper manualDeductionFlowMapper;

    @Autowired
    private TManualFeeInfoMapper manualFeeInfoMapper;

    @Override
    public ManualDeductionFlow getByBizSerial(String bizSerial) {

        if (StringUtils.isBlank(bizSerial)) {
            return null;
        }

        ManualDeductionFlowExample example = new ManualDeductionFlowExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);

        List<ManualDeductionFlow> manualDeductionFlows = this.manualDeductionFlowMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(manualDeductionFlows)) {
            return null;
        }

        return manualDeductionFlows.get(0);
    }

    @Override
    public List<ManualDeductionFlow> listByUidAndOrderNo(String uid, String orderNo) {

        if (StringUtils.isAnyBlank(uid, orderNo)) {
            return Collections.emptyList();
        }

        ManualDeductionFlowExample example = new ManualDeductionFlowExample();
        example.createCriteria().andOrderNoEqualTo(orderNo).andUidEqualTo(uid);
        example.setOrderByClause("created_at");

        return this.manualDeductionFlowMapper.selectByExample(example);
    }

    @Override
    public PageInfo<ManualDeductionFlow> listByQueryItems(ManualDeductionQueryInput manualDeductionQueryInput) {

        if (manualDeductionQueryInput == null) {
            return null;
        }

        ManualDeductionFlowExample example = new ManualDeductionFlowExample();
        example.setOrderByClause("created_at DESC");
        ManualDeductionFlowExample.Criteria criteria = example.createCriteria();

        final String uid = manualDeductionQueryInput.getUid();
        if (StringUtils.isNotBlank(uid)) {
            criteria.andUidEqualTo(uid);
        }

        final String orderNo = manualDeductionQueryInput.getOrderNo();
        if (StringUtils.isNotBlank(orderNo)) {
            criteria.andOrderNoEqualTo(orderNo);
        }

        final String cardId = manualDeductionQueryInput.getCardId();
        if (StringUtils.isNotBlank(cardId)) {
            criteria.andDeductCardEqualTo(cardId);
        }

        final String operator = manualDeductionQueryInput.getOperator();
        if (StringUtils.isNotBlank(operator)) {
            criteria.andCreatedByEqualTo(operator);
        }

        final String deductionStatus = manualDeductionQueryInput.getStatus();
        if (StringUtils.isNotBlank(deductionStatus)) {
            Constants.Status.StatusDetail statusDetail = Constants.Status.getStatusDetailMap().get(deductionStatus);
            if (statusDetail != null) {
                // 对页面传入的状态做范围查询的转换
                switch (deductionStatus) {
                    case Constants.Status.PROCESSING:
                        criteria.andStatusIn(Lists.newArrayList(Constants.Status.INIT,
                                Constants.Status.PRE_LOCK, Constants.Status.PROCESSING));
                        break;
                    case Constants.Status.SUCCESS:
                        criteria.andStatusIn(Lists.newArrayList(Constants.Status.PART_SUCCESS, Constants.Status.SUCCESS));
                        break;
                    case Constants.Status.FAILURE:
                        criteria.andStatusIn(Lists.newArrayList(Constants.Status.FAILURE, Constants.Status.INIT_ABORT,
                                Constants.Status.FAILURE_ABORT));
                        break;
                    default:
                        break;
                }
            }
        }

        final String startDate = manualDeductionQueryInput.getStartDate();
        if (StringUtils.isNotBlank(startDate)) {
            Date date = DateUtil.convert2Date(startDate, Constants.DATE_FORMAT_SHORT);
            if (date != null) {
                criteria.andCreatedAtGreaterThanOrEqualTo(date);
            }
        }

        final String endDate = manualDeductionQueryInput.getEndDate();
        if (StringUtils.isNotBlank(endDate)) {
            Date date = DateUtil.convert2Date(endDate, Constants.DATE_FORMAT_SHORT);
            if (date != null) {
                criteria.andCreatedAtLessThanOrEqualTo(date);
            }
        }
        List<String> userRoleList = ParameterThreadLocal.getEnterpriseValues();
        if (CollectionUtils.isEmpty(userRoleList)) {
            criteria.andUidNotLike(AccountingOperationUtil.JXD_PRE + "%");
        }
        if (userRoleList.size() == 1 && userRoleList.contains(AccountingOperationUtil.ZHIHE)) {
            criteria.andUidLike(AccountingOperationUtil.JXD_PRE + "%");
        }
        if (userRoleList.size() == 1 && userRoleList.contains(AccountingOperationUtil.SHUHE)) {
            criteria.andUidNotLike(AccountingOperationUtil.JXD_PRE + "%");
        }

        // ~ Pagination
        int currentPage = this.currentPage(manualDeductionQueryInput.getCurrentPage());
        int pageSize = this.pageSize(manualDeductionQueryInput.getPageSize());

        PageHelper.startPage(currentPage, pageSize, false);
        List<ManualDeductionFlow> manualDeductionFlows = this.manualDeductionFlowMapper.selectByExample(example);
        int count = this.manualDeductionFlowMapper.countByExample(example);

        PageInfo<ManualDeductionFlow> pageInfo = new PageInfo<>();
        pageInfo.setPageNum(currentPage);
        pageInfo.setPageSize(pageSize);
        pageInfo.setTotal(count);
        pageInfo.setList(manualDeductionFlows);

        return pageInfo;
    }

    @Override
    public int save(ManualDeductionFlow manualDeductionFlow) {

        if (manualDeductionFlow == null) {
            return 0;
        }

        return this.manualDeductionFlowMapper.insertSelective(manualDeductionFlow);
    }

    @Override
    public int updateByPrimaryKeySelective(ManualDeductionFlow manualDeductionFlow) {

        if (manualDeductionFlow == null || manualDeductionFlow.getId() <= 0) {
            return 0;
        }

        return this.manualDeductionFlowMapper.updateByPrimaryKeySelective(manualDeductionFlow);
    }

    @Override
    public List<TManualFeeInfo> getManualFeeInfoByBizSerial(String bizSerial) {
        TManualFeeInfoExample example = new TManualFeeInfoExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        return manualFeeInfoMapper.selectByExample(example);
    }

    @Override
    public void updateManualFeeInfo(ManualFeeInfo manualFeeInfo) {
        TManualFeeInfo record = new TManualFeeInfo();
        record.setStatusDesc(manualFeeInfo.getStatusDesc());
        record.setStatus(manualFeeInfo.getStatus());
        TManualFeeInfoExample example = new TManualFeeInfoExample();
        example.createCriteria().andBizSerialEqualTo(manualFeeInfo.getBizSerial());
        manualFeeInfoMapper.updateByExampleSelective(record, example);
    }

    // --------------------
    // Private
    // --------------------

    private int currentPage(Integer currentPage) {

        return currentPage == null ? 1 : (currentPage <= 0 ? 1 : currentPage);
    }

    private int pageSize(Integer pageSize) {

        return pageSize == null ? 1 : (pageSize <= 0 ? 1 : pageSize);
    }

    public void saveManualFeeInfo(List<ManualFeeInfo> manualFeeInfos, String bizSerial, String processing) {
        manualFeeInfos.forEach(v -> {
            TManualFeeInfo manualFeeInfo = new TManualFeeInfo();
            BeanUtils.copyProperties(v, manualFeeInfo);
            manualFeeInfo.setBizSerial(bizSerial);
            HashMap<Object, Object> extend = new HashMap<>();
            extend.put("loanFeeCreatedTime", v.getLoanFeeCreatedTime());
            extend.put("customerNo", v.getCustomerNo());
            extend.put("name", v.getName());
            extend.put("idNo", v.getIdNo());
            extend.put("mobile", v.getMobile());
            extend.put("loanFeePayCardList", v.getLoanFeePayCardList());
            manualFeeInfo.setExtend(extend.toString());
            manualFeeInfo.setStatusDesc("当前服务费人工扣款请求已提交");
            manualFeeInfo.setStatus(processing);
            manualFeeInfoMapper.insertSelective(manualFeeInfo);
        });
    }

    public List<TManualFeeInfo> queryManualFeeInfo(String orderNo, Integer stage) {
        TManualFeeInfoExample example = new TManualFeeInfoExample();

        example.createCriteria().andOrderNoEqualTo(orderNo).andStageEqualTo(stage);
        return manualFeeInfoMapper.selectByExample(example);
    }
}