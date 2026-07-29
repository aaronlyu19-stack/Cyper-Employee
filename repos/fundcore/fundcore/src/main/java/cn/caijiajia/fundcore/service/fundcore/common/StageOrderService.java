package cn.caijiajia.fundcore.service.fundcore.common;


import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreLendReconContext;
import cn.caijiajia.fundcore.bo.reconv2.StageOrderReconCondition;
import cn.caijiajia.fundcore.bo.req.StageOrderListReq;
import cn.caijiajia.fundcore.bo.setResult.SetResultOrder;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.OrderStatusExEnum;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.LENDING;
import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.PAY_OFF;

@Slf4j
@Service
public class StageOrderService extends BaseDbService {
    public static final List<String> SUCCESS_STATUS_LIST = Lists.newArrayList(StageOrderStatus.LENDING.toString(), StageOrderStatus.PAY_OFF.toString());

    public static final List<String> NOT_FAIL_STATUS_LIST = Lists.newArrayList(StageOrderStatus.LENDING.toString(), StageOrderStatus.UNKNOWN.toString());

    public static final StageOrder EMPTY = new StageOrder();
    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private BizFlowEngineService bizFlowEngineService;

    /**
     * 根据用户获取订单信息
     *
     * @param uid
     * @return
     */
    public List<StageOrder> queryStageOrderByUid(String uid) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andUidEqualTo(uid);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    /**
     * 根据uid和订单状态获取订单信息
     *
     * @param uid
     * @return
     */
    public List<StageOrder> queryStageOrderByUidAndStatus(String uid) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andUidEqualTo(uid).andHbStatusEqualTo(StageOrderStatus.LENDING.name()).andFundStatusEqualTo(StageOrderStatus.LENDING.name());
        return stageOrderMapper.selectByExample(stageOrderExample);
    }


    /**
     * 根据当前还款期号决定是否更新资方还款状态
     *
     * @param stageOrderNo
     * @param stagePlanNo
     */
    public void updateFundStatusToPayOff(String stageOrderNo, Integer stagePlanNo) {
        updateFundStatusToPayOffInner(stageOrderNo, stagePlanNo, null);
    }

    /**
     * 根据当前还款期号决定是否更新资方还款状态，指定还款日期
     *
     * @param stageOrderNo
     * @param stagePlanNo
     * @param payoffDt
     */
    public void updateFundStatusToPayOff(String stageOrderNo, Integer stagePlanNo, Date payoffDt) {
        updateFundStatusToPayOffInner(stageOrderNo, stagePlanNo, payoffDt);
    }

    /**
     * 直接更新订单为成功
     *
     * @param stageOrderNo
     */
    public void updateFundStatusToPayOff(String stageOrderNo) {
        updateFundStatusToPayOff(stageOrderNo, null);
    }

    /**
     * 根据当前还款期号决定是否更新资方还款状态，指定还款日期
     *
     * @param stageOrderNo
     * @param stagePlanNo
     * @param payoffDt
     */
    private void updateFundStatusToPayOffInner(String stageOrderNo, Integer stagePlanNo, Date payoffDt) {
        StageOrder stageOrder = getStageOrderByStageOrderNo(stageOrderNo);
        if (stagePlanNo == null || stageOrder.getTotalStage().equals(stagePlanNo)) {
            StageOrder order = new StageOrder();
            order.setId(stageOrder.getId());
            order.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            order.setFundRepayTime(payoffDt);
            order.setSettleUpAt(payoffDt == null ? new Date() : payoffDt);
            updateByPrimaryKeySelective(order);
        }
    }

    /**
     * 根据当前还款期号决定是否更新资方还款状态，指定还款日期
     *
     * @param stageOrder
     * @param payoffDt
     */
    public void updatePayOff(StageOrder stageOrder, Date payoffDt) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample)
                .andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
                .andFundStatusEqualTo(LENDING.name());
        StageOrder order = new StageOrder();
        order.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
        order.setFundRepayTime(payoffDt);
        order.setSettleUpAt(payoffDt == null ? new Date() : payoffDt);
        stageOrderMapper.updateByExampleSelective(order, stageOrderExample);
    }


    /**
     * 根据当前还款期号决定是否更新资方还款状态，指定还款日期
     *
     * @param stageOrderNo
     * @param payoffDt
     */
    public void updateOrderStatusToPayOff(String stageOrderNo, Date payoffDt) {
        StageOrder stageOrder = getStageOrderByStageOrderNo(stageOrderNo);
        if (stageOrder != null) {
            StageOrder order = new StageOrder();
            order.setId(stageOrder.getId());
            order.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            order.setFundRepayTime(payoffDt);
            order.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            order.setSettleUpAt(payoffDt == null ? new Date() : payoffDt);
            updateByPrimaryKeySelective(order);
        }
    }

    public StageOrderExample getStageOrderExample(String orderNo) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andStageOrderNoEqualTo(orderNo);
        return stageOrderExample;
    }

    public StageOrderExample getStageOrderExampleByLoanReceiptNo(String loanReceiptNo) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andLoanReceiptNoEqualTo(loanReceiptNo);
        return stageOrderExample;
    }

    public static Boolean isEmpty(StageOrder stageOrder) {
        return stageOrder == null || stageOrder == EMPTY;
    }

    /**
     * 根据transSerial获取订单信息
     *
     * @param transSerial
     * @return
     */
    public StageOrder getStageOrderByTransSerial(String transSerial) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andTransSerialEqualTo(transSerial);
        return getStageOrderByExample(stageOrderExample);
    }

    public StageOrder getStageOrderByFundAccountNo(String fundAccountNo) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andFundAccountNoEqualTo(fundAccountNo);
        return getStageOrderByExample(stageOrderExample);
    }

    public StageOrder getStageOrderByStageOrderNo(String stageOrderNo) {
        if (Strings.isNullOrEmpty(stageOrderNo)) {
            return null;
        }
        StageOrderExample stageOrderExample = getStageOrderExample(stageOrderNo);
        return getStageOrderByExample(stageOrderExample);

    }

    public StageOrder getStageOrderWithBLOBByStageOrderNo(String stageOrderNo) {
        if (Strings.isNullOrEmpty(stageOrderNo)) {
            return null;
        }
        StageOrderExample stageOrderExample = getStageOrderExample(stageOrderNo);
        return getStageOrderByExampleWithBLOB(stageOrderExample);

    }

    public StageOrder getStageOrderWithBLOBByLoanReceiptNo(String loanReceiptNo) {
        if (Strings.isNullOrEmpty(loanReceiptNo)) {
            return null;
        }
        StageOrderExample stageOrderExample = getStageOrderExampleByLoanReceiptNo(loanReceiptNo);
        return getStageOrderByExampleWithBLOB(stageOrderExample);

    }

    /**
     * 放款申请节点 将借据号更新到stage_order表FundAccountNo中
     * @param stageOrderNo stageOrderNo
     * @param bizSerial bizSerial
     * @param loanNo loanNo
     */
    public void updateFundAccountNo(String stageOrderNo, String bizSerial, String loanNo) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample)
                .andStageOrderNoEqualTo(stageOrderNo)
                .andBizSerialEqualTo(bizSerial);

        StageOrder order = new StageOrder();
        order.setFundAccountNo(loanNo);
        stageOrderMapper.updateByExampleSelective(order, stageOrderExample);
    }

    /**
     * 将授信申请号更新到订单表
     * @param uid    String
     * @param stageOrderNo String
     * @param creditApplyNo String
     */
    public void saveCreditApplyNoToStageOrder(String uid, String stageOrderNo,String creditApplyNo) {
        StageOrder stageOrder = getStageOrderByStageOrderNo(stageOrderNo);
        //&& StringUtils.isBlank(stageOrder.getCreditApplyNo()) 这个条件不要,有一种情况会拿上一次的授信号初始化到这个字段,这里做一下覆盖
        if (Objects.nonNull(stageOrder) ) {
            StageOrderExample stageOrderExample = new StageOrderExample();
            initStageOrderExampleCriteria().apply(stageOrderExample).andStageOrderNoEqualTo(stageOrderNo).
                    andUidEqualTo(uid).andBizSerialEqualTo(stageOrder.getBizSerial());
            //更新
            StageOrder order = new StageOrder();
            order.setCreditApplyNo(creditApplyNo);
            stageOrderMapper.updateByExampleSelective(order, stageOrderExample);
        }
    }

    public StageOrder getStageOrderByLoanReceiptNo(String loanReceiptNo) {
        if (Strings.isNullOrEmpty(loanReceiptNo)) {
            return null;
        }
        StageOrderExample stageOrderExample = getStageOrderExampleByLoanReceiptNo(loanReceiptNo);
        return getStageOrderByExample(stageOrderExample);

    }

    public boolean existLendingOrder(String uid, StageOrder stageOrder, Date endTime) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andUidEqualTo(uid)
                .andIdLessThan(stageOrder.getId())
                .andHbStatusNotIn(Lists.newArrayList(StageOrderStatus.LENDING.toString(), StageOrderStatus.FAILED.toString(), StageOrderStatus.PAY_OFF.toString()));
        return stageOrderMapper.countByExample(stageOrderExample) > 0;
    }

    public StageOrder getStageOrderByStageOrderNoThrowError(String stageOrderNo) {
        StageOrderExample stageOrderExample = getStageOrderExample(stageOrderNo);
        StageOrder stageOrderByExample = getStageOrderByExample(stageOrderExample);
        if (isEmpty(stageOrderByExample)) {
            throw new IllegalArgumentException("订单为空");
        }
        return stageOrderByExample;
    }

    /**
     * 查询指定日期放款成功的订单
     *
     * @param bizDt
     * @return
     */
    public List<StageOrder> querySuccessStageOrder(Date bizDt) {
        // 查询放款成功的订单
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample)
                .andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()))
                .andBizDateEqualTo(new DateTime(bizDt).withTimeAtStartOfDay().toDate());
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    /**
     * 查询指定日期放款成功的订单
     *
     * @param bizDt 业务日期
     * @return 订单列表
     */
    public List<StageOrder> querySuccessStageOrderWithBLOB(Date bizDt) {
        // 查询放款成功的订单
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample)
                .andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()))
                .andBizDateEqualTo(new DateTime(bizDt).withTimeAtStartOfDay().toDate());
        return stageOrderMapper.selectByExampleWithBLOBs(stageOrderExample);
    }


    /**
     * 查询指定日期范围放款成功的订单
     * @param startDate,endDate
     * @return
     */
    public List<StageOrder> querySuccessStageOrderByScope(Date startDate,Date endDate) {
        // 查询放款成功的订单
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample)
                .andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()))
                .andBizDateGreaterThan(new DateTime(startDate).withTimeAtStartOfDay().toDate())
                .andBizDateLessThanOrEqualTo(new DateTime(endDate).withTimeAtStartOfDay().toDate());
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    /**
     * 查询指定日期放款的订单
     *
     * @param bizDt
     * @return
     */
    public List<StageOrder> queryStageOrder(Date bizDt) {
        // 查询放款成功的订单
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample)
                .andHbStatusIn(Lists.newArrayList(StageOrderStatus.FAILED.name()))
                .andBizDateEqualTo(new DateTime(bizDt).withTimeAtStartOfDay().toDate());
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    public List<StageOrder> querySuccessStageOrderByDateAndOrderNo(Date bizDt, List<String> stageOrderNos) {
        // 查询放款成功的订单
        StageOrderExample example = new StageOrderExample();
        StageOrderExample.Criteria criteria = initStageOrderExampleCriteria().apply(example)
                .andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()))
                .andBizDateEqualTo(new DateTime(bizDt).withTimeAtStartOfDay().toDate());
        if (CollectionUtils.isNotEmpty(stageOrderNos)) {
            criteria.andStageOrderNoIn(stageOrderNos);
        }
        return stageOrderMapper.selectByExample(example);
    }

    public void uploadStageOrderByStageOrderNo(StageOrder uploadStageOrder, String stageOrderNo) {
        StageOrderExample stageOrderExample = getStageOrderExample(stageOrderNo);
        stageOrderMapper.updateByExampleSelective(uploadStageOrder, stageOrderExample);
    }

    public void uploadStageOrderStatus(StageOrderExample stageOrderExample, StageOrderStatus stageOrderStatus) {
        StageOrder uploadStageOrder = new StageOrder();
        uploadStageOrder.setHbStatus(stageOrderStatus.toString());
        uploadStageOrder.setFundStatus(stageOrderStatus.toString());
        stageOrderMapper.updateByExampleSelective(uploadStageOrder, stageOrderExample);
    }

    public int updateByStageOrderNos(StageOrder uploadStageOrder, List<String> stageOrderNos) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andStageOrderNoIn(stageOrderNos);
        return stageOrderMapper.updateByExampleSelective(uploadStageOrder, stageOrderExample);
    }

    public StageOrder getStageOrderLoanReceiptNo(String loanReceiptNo) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andLoanReceiptNoEqualTo(loanReceiptNo);
        return getStageOrderByExample(stageOrderExample);
    }

    public List<StageOrder> listByLoanReceiptNo(String loanReceiptNo) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andLoanReceiptNoEqualTo(loanReceiptNo);
        List<StageOrder> stageOrders = stageOrderMapper.selectByExample(stageOrderExample);
        return stageOrders;
    }

    public List<StageOrder> listByTransSerial(String transSerial) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andTransSerialEqualTo(transSerial);
        List<StageOrder> stageOrders = stageOrderMapper.selectByExample(stageOrderExample);
        return stageOrders;
    }

    public StageOrder getStageOrderBizSerial(String bizSerial) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andBizSerialEqualTo(bizSerial);
        return getStageOrderByExample(stageOrderExample);

    }

    private StageOrder getStageOrderByExample(StageOrderExample stageOrderExample) {
        List<StageOrder> stageOrders = stageOrderMapper.selectByExample(stageOrderExample);
        if (CollectionUtils.isEmpty(stageOrders)) {
            return null;
        } else {
            return stageOrders.get(0);
        }
    }

    public List<StageOrder> getStageOrdersByExample(StageOrderExample stageOrderExample) {
        List<StageOrder> stageOrders = stageOrderMapper.selectByExample(stageOrderExample);
        if (CollectionUtils.isEmpty(stageOrders)) {
            return null;
        } else {
            return stageOrders;
        }
    }

    public StageOrder getStageOrderWithBLOBBizSerial(String bizSerial) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andBizSerialEqualTo(bizSerial);
        return getStageOrderByExampleWithBLOB(stageOrderExample);
    }

    public StageOrder getStageOrderWithBLOBByTransSerialNo(String transSerialNo) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andTransSerialEqualTo(transSerialNo);
        return getStageOrderByExampleWithBLOB(stageOrderExample);
    }


    private StageOrder getStageOrderByExampleWithBLOB(StageOrderExample stageOrderExample) {
        List<StageOrder> stageOrders = stageOrderMapper.selectByExampleWithBLOBs(stageOrderExample);
        if (CollectionUtils.isEmpty(stageOrders)) {
            return null;
        } else {
            return stageOrders.get(0);
        }
    }

    @Transactional(rollbackFor = Exception.class,propagation = Propagation.SUPPORTS)
    public void updateByPrimaryKeySelective(StageOrder record) {
        stageOrderMapper.updateByPrimaryKeySelective(record);
    }

    public void updateByPrimaryKey(StageOrder record) {
        stageOrderMapper.updateByPrimaryKey(record);
    }


    public LendTransBo getLendTransBo(StageOrder stageOrder) {
        BfFlowInfo bizFlowTaskByBizSerial = bizFlowEngineService.findBizFlowTaskByBizSerial(stageOrder.getBizSerial());
        if (bizFlowTaskByBizSerial == null) {
            return null;
        } else {
            JSONObject jsonObject = JSONObject.parseObject(bizFlowTaskByBizSerial.getRequestParam());
            try {
                if (LendTransBo.class.equals(this.getClass().getClassLoader().loadClass(jsonObject.getString("class")))) {
                    String value = jsonObject.getString("value");
                    return JSONObject.parseObject(value, LendTransBo.class);
                } else {
                    return null;
                }
            } catch (ClassNotFoundException e) {
                return null;
            }
        }
    }

    public StageOrder fistStageOrderById(String uid) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample)
                .andUidEqualTo(uid);
        stageOrderExample.setOrderByClause("id asc limit 1");
        return stageOrderMapper.selectByExample(stageOrderExample).get(0);
    }

    // 统计指定日期放款成功的订单
    public Integer countSuccessOrderByDate(Date date) {
        StageOrderExample stageOrderExample = createSuccessOrderExampleByDate(date);
        return stageOrderMapper.countByExample(stageOrderExample);
    }

    public List<StageOrder> getSuccessOrderByLimit(Date date, Integer begin, Integer limit) {
        StageOrderExample stageOrderExample = setLimitQuery(createSuccessOrderExampleByDate(date), begin, limit);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    public StageOrderExample createSuccessOrderExampleByDate(Date date) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andBizDateEqualTo(date).andHbStatusIn(SUCCESS_STATUS_LIST);
        return stageOrderExample;
    }

    public StageOrderExample setLimitQuery(StageOrderExample stageOrderExample, Integer begin, Integer limit) {
        stageOrderExample.setOrderByClause("id limit " + begin + "," + limit);
        return stageOrderExample;
    }

    public boolean existNotFailOrderByUid(String uid) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andUidEqualTo(uid).andHbStatusIn(NOT_FAIL_STATUS_LIST);
        stageOrderExample.setOrderByClause("id asc limit 1");
        return stageOrderMapper.countByExample(stageOrderExample) > 0;
    }

    public List<StageOrder> getInLendingOrderByUid(String uid) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andUidEqualTo(uid).andHbStatusEqualTo(StageOrderStatus.LENDING.toString());
        stageOrderExample.setOrderByClause("id asc limit 1");
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    public List<StageOrder> getInLendingOrderWithBLOBsByUid(String uid) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andUidEqualTo(uid).andHbStatusEqualTo(StageOrderStatus.LENDING.toString());
        stageOrderExample.setOrderByClause("id asc limit 1");
        return stageOrderMapper.selectByExampleWithBLOBs(stageOrderExample);
    }

    public StageOrder selectOrderByUidAndBizSerial(String uid, String bizSerial) {
        StageOrderExample orderByUidAndBizSerial = createOrderByUidAndBizSerial(uid, bizSerial);
        List<StageOrder> stageOrderList = stageOrderMapper.selectByExample(orderByUidAndBizSerial);
        if (CollectionUtils.isNotEmpty(stageOrderList)) {
            return stageOrderList.get(0);
        }
        return null;
    }

    public StageOrderExample createOrderByUidAndBizSerial(String uid, String bizSerial) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andUidEqualTo(uid).andBizSerialEqualTo(bizSerial);
        stageOrderExample.setOrderByClause("id asc limit 1");
        return stageOrderExample;
    }

    public int getOrderByUidAndStatus(String uid, StageOrderStatus status) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andUidEqualTo(uid).andFundStatusEqualTo(status.toString());
        return stageOrderMapper.countByExample(stageOrderExample);
    }

    /**
     * 根据订单号更新申请号
     *
     * @param applyNo
     * @param stageOrderNo
     */
    public void updateTransSerialNoByOrderNo(String applyNo, String stageOrderNo) {
        StageOrder uploadStageOrder = new StageOrder();
        uploadStageOrder.setTransSerial(applyNo);
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andStageOrderNoEqualTo(stageOrderNo);
        stageOrderMapper.updateByExampleSelective(uploadStageOrder, stageOrderExample);
    }

    /**
     * 判断当期是否为提前结清(处理前一期在到期还款日前结清，而后一期在前一期的宽限期内提前结清。前一期为到期还款，后一期为提前结清)
     *
     * @param compensateDays
     * @param stagePlan
     * @param stageOrder
     * @return
     */
    public boolean isSettleUpAt(Integer compensateDays, StagePlan stagePlan, StageOrder stageOrder) {
        boolean isSettleUpAt = false;
        //第二期提前结清，第二期还款日全部提前结清
        if (!stagePlan.getHbRepaidTime().equals(stageOrder.getSettleUpAt())) {
            Date minRepay = stagePlan.getRepayDate();
            Date settleUpAt = stageOrder.getSettleUpAt();
            Date date = new DateTime(minRepay).plusDays(compensateDays + 1).withTimeAtStartOfDay().toDate();
            if (DateUtils.compareDate(minRepay, settleUpAt) < 0 && DateUtils.compareDate(date, settleUpAt) > 0) {
                isSettleUpAt = true;
            }
        }
        return isSettleUpAt;
    }

    /**
     * 替换订单号
     *
     * @param newStageOrderNo
     * @param stageOrderNo
     */
    public void replaceStageOrderNo(String newStageOrderNo, String stageOrderNo) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andStageOrderNoEqualTo(stageOrderNo);
        StageOrder order = new StageOrder();
        order.setStageOrderNo(newStageOrderNo);
        stageOrderMapper.updateByExampleSelective(order, stageOrderExample);
    }

    public List<StageOrder> queryOrders(List<String> orderNos) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andStageOrderNoIn(orderNos);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    public List<StageOrder> queryOrdersNotNull(List<String> orderNos) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        if(CollectionUtils.isNotEmpty(orderNos)) {
            initStageOrderExampleCriteria().apply(stageOrderExample).andStageOrderNoIn(orderNos);
            return stageOrderMapper.selectByExample(stageOrderExample);
        }else{
            return null;
        }
    }

    /**
     * 通过借据号list查询订单表list
     */
    public List<StageOrder> queryOrdersByLoan(List<String> loanReceiptNo) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andLoanReceiptNoIn(loanReceiptNo);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    /**
     * 查询订单放款时间
     * 未查询到返回当前时间
     */
    public Date getBizDate(String stageOderNo) {
        if (StringUtils.isNotBlank(stageOderNo)) {
            StageOrder stageOrder = getStageOrderByStageOrderNo(stageOderNo);
            if (stageOrder != null) {
                return stageOrder.getBizDate() != null ? stageOrder.getBizDate() : new Date();
            }
        }
        return new Date();
    }

    /**
     * 查询指定日期所有的订单
     *
     * @param bizDt
     * @return
     */
    public List<StageOrder> queryStageOrderByBizDate(Date bizDt) {
        // 查询放款成功的订单
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample)
                .andBizDateEqualTo(new DateTime(bizDt).withTimeAtStartOfDay().toDate());
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    /**
     * 查询指定用户放款成功或结清的订单
     *
     * @param uid
     * @return
     */
    public List<StageOrder> getSuccessStageOrderByUid(String uid) {
        // 查询放款成功的订单
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample)
                .andUidEqualTo(uid).andHbStatusIn(Lists.newArrayList(LENDING.name(), PAY_OFF.name()));
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    /**
     * 查询指定用户放款成功或结清的订单最早
     *
     * @param uid
     * @return
     */
    public List<StageOrder> getSuccessStageOrderByUidLimitByIdASC(String uid) {
        // 查询放款成功的订单
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample)
                .andUidEqualTo(uid).andHbStatusIn(Lists.newArrayList(LENDING.name(), PAY_OFF.name()));
        stageOrderExample.setOrderByClause("id asc limit 1");
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    /**
     * 查询指定用户放款成功或结清的订单最新的订单
     *
     * @param uid
     * @return
     */
    public StageOrder getSuccessStageOrderByUidLimitByIdDesc(String uid) {
        // 查询放款成功的订单
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample)
                .andUidEqualTo(uid).andHbStatusIn(Lists.newArrayList(LENDING.name(), PAY_OFF.name()));
        stageOrderExample.setOrderByClause("id desc limit 1");
        List<StageOrder> list = stageOrderMapper.selectByExampleWithBLOBs(stageOrderExample);
        return list.isEmpty() ? null : list.get(0);
    }

    public StageOrder getStageOrderWithBLOBsByOrderNo(String orderNo) {
        if (Strings.isNullOrEmpty(orderNo)) {
            return null;
        }
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andStageOrderNoEqualTo(orderNo);
        List<StageOrder> stageOrders = stageOrderMapper.selectByExampleWithBLOBs(stageOrderExample);
        if (CollectionUtils.isEmpty(stageOrders)) {
            return null;
        } else {
            return stageOrders.get(0);
        }
    }

    /**
     * 根据订单号和资方状态，查询总数量
     *
     * @param orderNos
     * @param fundStatus
     * @return
     */
    public Integer getOrderCountByOrderNosAndFundStatus(List<String> orderNos, String fundStatus) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andStageOrderNoIn(orderNos).andFundStatusEqualTo(fundStatus);
        return stageOrderMapper.countByExample(stageOrderExample);
    }

    public void insertSelective(StageOrder stageOrder) {
        stageOrderMapper.insertSelective(stageOrder);
    }

    public void updateOrderByBizSerial(StageOrder stageOrder, String bizSerial) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andBizSerialEqualTo(bizSerial);
        stageOrderMapper.updateByExampleSelective(stageOrder, stageOrderExample);
    }

    public int updateOrderByOrderNo(StageOrder stageOrder, String stageOrderNo) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andStageOrderNoEqualTo(stageOrderNo);
        return stageOrderMapper.updateByExampleSelective(stageOrder, stageOrderExample);
    }

    public List<StageOrder> getOrderByUidAndHbStatus(String uid, List<String> hbStatus) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andHbStatusIn(hbStatus)
                .andUidEqualTo(uid);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    public List<StageOrder> getOrderByUidAndFundStatus(String uid, List<String> fundStatus) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andFundStatusIn(fundStatus)
                .andUidEqualTo(uid);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    public List<StageOrder> getOrdersByHbStatusAndBizDate(List<String> hbStatus, Date bizDate) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andHbStatusIn(hbStatus).andBizDateEqualTo(bizDate);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    /**
     * 查询需要回灌的协议的订单专用
     *
     * @param hbStatus
     * @param execDt
     * @param pageSplit
     * @return
     */
    public List<StageOrder> getEsignRechargeOrders(List<String> hbStatus, Date execDt, String pageSplit) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andHbStatusIn(hbStatus)
                .andBizDateEqualTo(new DateTime(execDt).withTimeAtStartOfDay().toDate());
        stageOrderExample.setOrderByClause("stage_order_no desc " + pageSplit);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    /**
     * 根据bizDate查询所有订单
     *
     * @param bizDate
     * @return
     */
    public List<StageOrder> getOrdersByBizDate(Date bizDate) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andBizDateEqualTo(bizDate);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    @Transactional(rollbackFor = Exception.class,propagation = Propagation.SUPPORTS)
    public void updateOrderByOrderNoAndFundStatus(StageOrder recordStage, String orderNo, String fundStatus) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample)
                .andStageOrderNoEqualTo(orderNo)
                .andFundStatusEqualTo(fundStatus);
        stageOrderMapper.updateByExampleSelective(recordStage, stageOrderExample);
    }

    public List<StageOrder> getOrdersByFundStatusAndBizDate(List<String> fundStatus, Date bizDate) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andFundStatusIn(fundStatus).andBizDateEqualTo(bizDate);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    public List<SetResultOrder> getOrderList(StageOrderListReq req) {
        return stageOrderMapper.getOrderList(req);
    }

    public void updateByPrimaryKeyWithBLOBs(StageOrder stageOrder) {
        stageOrderMapper.updateByPrimaryKeyWithBLOBs(stageOrder);
    }

    public List<StageOrder> getOrdersByHbAndFundStatus(String hbStatus, String fundStatus) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andHbStatusEqualTo(hbStatus).andFundStatusEqualTo(fundStatus);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    public void updateOrderByLoanNoAndFundStatus(StageOrder record, String loanReceiptNo, String fundStatus) {
        StageOrderExample updateOrderExample = new StageOrderExample();
        updateOrderExample.createCriteria()
                .andLoanReceiptNoEqualTo(loanReceiptNo)
                .andFundStatusEqualTo(fundStatus);
        stageOrderMapper.updateByExampleSelective(record, updateOrderExample);
    }

    /**
     * 获取用户的第一个放款成功订单
     *
     * @param uid
     * @return
     */
    public StageOrder getLeastOrderByUid(String uid) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria().andUidEqualTo(uid)
                .andHbStatusIn(Lists.newArrayList(Lists.newArrayList(LENDING.name(), PAY_OFF.name())));
        stageOrderExample.setOrderByClause("id asc limit 1");
        List<StageOrder> stageOrders = stageOrderMapper.selectByExample(stageOrderExample);
        if (CollectionUtils.isEmpty(stageOrders)) {
            return null;
        } else {
            return stageOrders.get(0);
        }
    }

    public List<StageOrder> querySortStageOrderByUid(String uid) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andUidEqualTo(uid);
        stageOrderExample.setOrderByClause("updated_at desc limit 1");
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    /**
     * 直接更新订单为成功
     *
     * @param stageOrderNo
     */
    public void updateLendingOrderFundStatusToPayOff(String stageOrderNo, Date repayDate) {
        StageOrderExample example = new StageOrderExample();
        example.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name());
        StageOrder updateStageOrder = new StageOrder();
        updateStageOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
        updateStageOrder.setFundRepayTime(repayDate);
        stageOrderMapper.updateByExampleSelective(updateStageOrder, example);
    }


    @Transactional(rollbackFor = Exception.class)
    public int updateLendReconResult(String stageOrderNo, ReconResultStatus resultStatus, FundCoreLendReconContext right) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria()
                .apply(stageOrderExample)
                .andStageOrderNoEqualTo(stageOrderNo);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setReconState(resultStatus.name());
        Optional.ofNullable(right.getFirstLoanTag()).ifPresent(firstLoanTag -> stageOrder.setFirstLoanTag(firstLoanTag.toString()));
        return stageOrderMapper.updateByExampleSelective(stageOrder, stageOrderExample);
    }


    public Integer getCountByCondition(StageOrderReconCondition condition) {
        StageOrderExample example = new StageOrderExample();
        StageOrderExample.Criteria criteria = example.createCriteria()
                .andBizDateEqualTo(condition.getReconDate())
                .andFundEqualTo(condition.getBank())
                .andHbStatusIn(SUCCESS_STATUS_LIST);
        if (condition.getReconResultStatus() != null) {
            criteria.andReconStateEqualTo(condition.getReconResultStatus().name());
        }
        return stageOrderMapper.countByExample(example);
    }

    public List<StageOrder> getStageOrderByCondition(StageOrderReconCondition condition) {
        StageOrderExample example = new StageOrderExample();
        StageOrderExample.Criteria criteria = example.createCriteria()
                .andBizDateEqualTo(condition.getReconDate())
                .andFundEqualTo(condition.getBank())
                .andHbStatusIn(condition.getHbStatusList());
        if (condition.getReconResultStatus() != null) {
            criteria.andReconStateEqualTo(condition.getReconResultStatus().name());
        }
        return stageOrderMapper.selectByExample(example);
    }

    public Long sumByCondition(StageOrderReconCondition condition) {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setBizDate(condition.getReconDate());
        stageOrder.setFund(condition.getBank());
        return stageOrderMapper.sumByCondition(stageOrder);
    }

    public List<StageOrder> getOrdersByHbStatusAndBizDateAndAssetId(List<String> hbStatus, Date bizDate, String assetId) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andHbStatusIn(hbStatus).andBizDateEqualTo(bizDate).andAssetIdEqualTo(assetId);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }


    /**
     * 查询6小时以上三天以内状态为UNKNOW的订单
     */
    public List<StageOrder> queryPausedOrder() {
        StageOrderExample example = new StageOrderExample();
        Calendar calendarHour = Calendar.getInstance();
        calendarHour.add(Calendar.HOUR, -6);
        Calendar calendarDay = Calendar.getInstance();
        calendarDay.add(Calendar.DATE, -7);
        example.createCriteria()
                .andHbStatusEqualTo(StagePlanStatusEnum.UNKNOWN.name())
                .andCreatedAtGreaterThanOrEqualTo(calendarDay.getTime())
                .andCreatedAtLessThanOrEqualTo(calendarHour.getTime());
        List<StageOrder> stageOrders = stageOrderMapper.selectByExample(example);
        return stageOrders;
    }

    /**
     * 根据stageOrderNo 查询 StageOrder
     * @param stageOrderNo
     * @return
     */
    public StageOrder getLoanReceiptNoByOrderNo(String stageOrderNo) {
        StageOrderExample example = new StageOrderExample();
        ArrayList<String> fundStatusIn = new ArrayList<>();
        fundStatusIn.add(OrderStatusExEnum.LENDING.name());
        fundStatusIn.add(OrderStatusExEnum.PAY_OFF.name());
       initStageOrderExampleCriteria().apply(example).andFundStatusIn(fundStatusIn).andStageOrderNoEqualTo(stageOrderNo);
        List<StageOrder> stageOrderList = stageOrderMapper.selectByExample(example);
        if(CollectionUtils.isNotEmpty(stageOrderList)){
            return stageOrderList.get(0);
        }else {
            return null;
        }
    }

    /**
     * 根据指定资方和订单号查询订单
     * @param orderNo
     * @param bank
     * @return
     */
    public StageOrder getStageOrderByOrderAndFund(String orderNo,String bank){
        StageOrderExample example = new StageOrderExample();
        StageOrderExample.Criteria criteria = example.createCriteria().andStageOrderNoEqualTo(orderNo);
        if (StringUtils.isNotBlank(bank)) {
            criteria.andFundEqualTo(bank);
        }
        List<StageOrder> stageOrderList = stageOrderMapper.selectByExample(example);
        if(CollectionUtils.isNotEmpty(stageOrderList)){
            return stageOrderList.get(0);
        }else {
            return null;
        }
    }

    public List<StageOrder> listByOrderNo(List<String> orderNoList) {
        ArrayList<String> hbStatusList = new ArrayList<>();
        hbStatusList.add(OrderStatusExEnum.LENDING.name());
        hbStatusList.add(OrderStatusExEnum.PAY_OFF.name());
        StageOrderExample example = new StageOrderExample();
        example.createCriteria().andStageOrderNoIn(orderNoList).andFundStatusIn(hbStatusList);
        return stageOrderMapper.selectByExample(example);
    }

    /**
     * 按资方查询fund_status为LENDING的订单，stageOrderNos非空时附加过滤
     */
    public List<StageOrder> queryLendingOrdersByFund(String bank, List<String> stageOrderNos) {
        StageOrderExample example = new StageOrderExample();
        StageOrderExample.Criteria criteria = example.createCriteria()
                .andFundEqualTo(bank)
                .andFundStatusEqualTo(StageOrderStatus.LENDING.name());
        if (CollectionUtils.isNotEmpty(stageOrderNos)) {
            criteria.andStageOrderNoIn(stageOrderNos);
        }
        return stageOrderMapper.selectByExample(example);
    }

    public List<StageOrder> getOrderByStatusAndBizDateBetween( Date strDate, Date endDate,String bank) {
        ArrayList<String> hbStatusList = new ArrayList<>();
        hbStatusList.add(OrderStatusExEnum.LENDING.name());
        hbStatusList.add(OrderStatusExEnum.PAY_OFF.name());
        StageOrderExample example = new StageOrderExample();
        example.createCriteria().andBizDateBetween(strDate,endDate).andFundStatusIn(hbStatusList).andFundEqualTo(bank);
        return stageOrderMapper.selectByExample(example);
    }
    /**
     * 通过借据号list查询订单表list
     */
    public List<StageOrder> queryOrdersByOrderOnAndPayOff(List<String> stageOrderlsit) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andStageOrderNoIn(stageOrderlsit).andFundStatusEqualTo(PAY_OFF.name());
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    public List<StageOrder> queryOrdersByLoanAndPayOffBetween(Date strReceiptTime,Date endReceiptTime,String bank) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andFundRepayTimeBetween(strReceiptTime,endReceiptTime).andFundStatusEqualTo(PAY_OFF.name()).andFundEqualTo(bank);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    public List<StageOrder> queryOrdersByLoanAndPayOffBetween(Date strReceiptTime,Date endReceiptTime,String bank,String assetId) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andFundRepayTimeBetween(strReceiptTime,endReceiptTime).andFundStatusEqualTo(PAY_OFF.name()).andFundEqualTo(bank)
                .andAssetIdEqualTo(assetId);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    public List<StageOrder> getOrdersByFundStatusAndFundRepayTime(List<String> fundStatus, Date bizDate) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andFundStatusIn(fundStatus).andFundRepayTimeBetween(bizDate,DateUtils.addDay(bizDate,1));
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    public List<StageOrder> queryOrdersByOrderNo(List<String> orderNolist) {
        ArrayList<String> hbStatusList = new ArrayList<>();
        hbStatusList.add(OrderStatusExEnum.LENDING.name());
        hbStatusList.add(OrderStatusExEnum.PAY_OFF.name());
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andStageOrderNoIn(orderNolist).andFundStatusIn(hbStatusList);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }
    public List<StageOrder> queryOrdersByLoan(Date strReceiptTime,Date endReceiptTime,String bank) {
        ArrayList<String> hbStatusList = new ArrayList<>();
        hbStatusList.add(OrderStatusExEnum.LENDING.name());
        hbStatusList.add(OrderStatusExEnum.PAY_OFF.name());
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andBizDateBetween(strReceiptTime, endReceiptTime).andFundStatusIn(hbStatusList).andFundEqualTo(bank);
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    /**
     * 根据交易流水号+银行编码修改UNKNOWN状态的订单为失败状态
     * @author bazhandao
     * @date 2023-11-23
     * @param bizSerial
     * @param bank
     */
    public void updateOrder2Failed(String bizSerial, String bank) {
        // update stage_order set hb_status = 'FAILED', fund_status = 'FAILED' where biz_serial = '' and fund = '' and hb_status = 'UNKNOWN';
        StageOrderExample example = new StageOrderExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial)
                .andFundEqualTo(bank)
                .andHbStatusEqualTo(OrderStatusExEnum.UNKNOWN.name());
        StageOrder updateStageOrder = new StageOrder();
        updateStageOrder.setFundStatus(OrderStatusExEnum.FAILED.name());
        updateStageOrder.setHbStatus(OrderStatusExEnum.FAILED.name());
        stageOrderMapper.updateByExampleSelective(updateStageOrder, example);
    }

    public List<StageOrder> getOrdersByUidAndAssetIdAndHbStatus(String uid, List<String> assetIdList, List<String> hbStatus) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        StageOrderExample.Criteria criteria = initStageOrderExampleCriteria().apply(stageOrderExample).andUidEqualTo(uid).andHbStatusIn(hbStatus);
        if (CollectionUtils.isNotEmpty(assetIdList)) {
            criteria.andAssetIdIn(assetIdList);
        }
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    /**
     * 根据指定资方和订单号查询订单
     * @param orderNo
     * @param bank
     * @return
     */
    public StageOrder getStageOrderWithBLOBsByOrderNoAndFund(String orderNo,String bank){
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria().andStageOrderNoEqualTo(orderNo).andFundEqualTo(bank);
        List<StageOrder> stageOrders = stageOrderMapper.selectByExampleWithBLOBs(stageOrderExample);
        if (CollectionUtils.isEmpty(stageOrders)) {
            return null;
        } else {
            return stageOrders.get(0);
        }
    }

    /**
     * 根据transSerial获取订单信息
     *
     * @param transSerial
     * @return
     */
    public StageOrder getStageOrderByTransSerialByFund(String transSerial, String fund) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria().andTransSerialEqualTo(transSerial).andFundEqualTo(fund);
        return getStageOrderByExample(stageOrderExample);
    }

    /**
     * 根据订单号和资方插入 资方的借据号
     *
     * @param bank
     * @param stageOrderNo
     * @param loanNo
     */
    public void insertLoanNoToOrder(String bank, String stageOrderNo, String loanNo) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria().andStageOrderNoEqualTo(stageOrderNo).andFundEqualTo(bank);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo(loanNo);
        stageOrderMapper.updateByExampleSelective(stageOrder, stageOrderExample);
    }

    /**
     * 获取订单表扩展字段信息
     *
     * @param orderNo 订单号
     * @return 扩展字段BO
     */
    public OrderExtendBo queryOrderExtendBo(String orderNo) {
        OrderExtendBo orderExtendBo = null;
        try {
            if (StringUtils.isNotBlank(orderNo)) {
                StageOrder order = getStageOrderWithBLOBByStageOrderNo(orderNo);
                orderExtendBo = parseExtendToObject(order.getId(), order.getExtend());
            }
        } catch (Exception e) {
            log.warn("{}查询订单表extend字段异常", orderNo, e);
        }
        return orderExtendBo;
    }

    /**
     * 解析订单表的extend字段
     *
     * @param id 订单表id
     * @param extend 订单表的extend字段
     * @return OrderExtendBo
     */
    public OrderExtendBo parseExtendToObject(Integer id, String extend) {
        OrderExtendBo orderExtendBo = null;
        try {
            if (StringUtils.isNotBlank(extend)) {
                orderExtendBo = JSONObject.parseObject(extend, OrderExtendBo.class);
            }
        } catch (Exception e) {
            log.warn("订单表id为:{}, 扩展字段extend解析失败", id, e);
        }
        return orderExtendBo;
    }

    /**
     * 解析订单表的resp_info字段
     *
     * @param id 订单表id
     * @param respInfo 订单表的resp_info字段
     * @return LendProcessParam
     */
    public LendProcessParam parseRespInfoToObject(Integer id, String respInfo) {
        LendProcessParam lendParam = null;
        try {
            lendParam = JSONObject.parseObject(respInfo, LendProcessParam.class);
        } catch (Exception e) {
            log.warn("订单表id为:{}, 扩展字段extend解析失败", id, e);
        }
        return lendParam;
    }

    public void clearStageDebtInfo(String fund, Long id) {
        stageOrderMapper.clearStageDebtInfo(fund, id);
    }

    /**
     * 根据uid,查询最新一笔结清的订单
     *
     * @param uid 用户id
     * @param fundStatus 资方状态
     * @return 订单信息
     */
    public StageOrder queryOrderByUidAndFundStatus(String uid, List<String> fundStatus) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        initStageOrderExampleCriteria().apply(stageOrderExample).andFundStatusIn(fundStatus)
                .andUidEqualTo(uid);
        stageOrderExample.setOrderByClause("fund_repay_time desc,id desc limit 1");
        List<StageOrder> stageOrders =  stageOrderMapper.selectByExample(stageOrderExample);
        if (CollectionUtils.isEmpty(stageOrders)) {
            return null;
        } else {
            return stageOrders.get(0);
        }
    }
}
