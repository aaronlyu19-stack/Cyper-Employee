package cn.caijiajia.accountingoperation.converter;

import cn.caijiajia.accountingoperation.common.bo.workorder.AttachmentBo;
import cn.caijiajia.accountingoperation.common.constants.TuominEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.req.IncomeTradeQueryReq;
import cn.caijiajia.accountingoperation.common.req.IncomeTradeReq;
import cn.caijiajia.accountingoperation.common.req.SubmitReverseWorkOrderReq;
import cn.caijiajia.accountingoperation.common.resp.GetRepayReverseWorkOrderResp;
import cn.caijiajia.accountingoperation.common.resp.IncomeTradeResp;
import cn.caijiajia.accountingoperation.common.resp.RepayReverseWorkOrderWithUidResp;
import cn.caijiajia.accountingoperation.common.resp.WorkOrderRepayReverse;
import cn.caijiajia.accountingoperation.common.resp.repayreverse.RepayReverseAccountTradResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.MetaRepayReverse;
import cn.caijiajia.accountingoperation.domain.WorkOrderRepayReverseWithBLOBs;
import cn.caijiajia.accountingoperation.service.RepayReverseService;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.req.repay.GetRepayAccountTradeReq;
import cn.caijiajia.loan.common.req.repayreverse.MetaGetsAccountTradeReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Name: RepayReverseConverter<br>
 * Date: 2018/5/9<br>
 * Time: 上午10:45<br>
 *
 * @author yaocheng
 */
@Component
public class RepayReverseConverter {

    @Autowired
    private AccountTradeRespConverter accountTradeRespConverter;

    @Autowired
    private RepayReverseService repayReverseService;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @Autowired
    private Configs configs;

    public static List<WorkOrderRepayReverseWithBLOBs> toWorkOrderRepayReverseWithBLOBs(IncomeTradeReq tradeReq, SubmitReverseWorkOrderReq req) {

        final String workOrderNo = req.getWorkOrderNo();
        final Date operateDate = new Date();
        final List<WorkOrderRepayReverseWithBLOBs> list = Lists.newArrayList();
        list.add(newRepayReverseWorkOrder(tradeReq, req, workOrderNo, operateDate));
        for (IncomeTradeReq incomeTradeReq : tradeReq.getSubIncomeTrades()) {
            list.add(newRepayReverseWorkOrder(incomeTradeReq, req, workOrderNo, operateDate));
        }
        return list;
    }

    /**
     * 新的提交冲正工单
     * @param tradeReq tradeReq
     * @param req req
     * @return list
     */
    public static List<WorkOrderRepayReverseWithBLOBs> toWorkOrderRepayReverseWithBLOBsNew(IncomeTradeReq tradeReq, SubmitReverseWorkOrderReq req) {
        final String workOrderNo = req.getWorkOrderNo();
        final Date operateDate = new Date();
        final List<WorkOrderRepayReverseWithBLOBs> list = Lists.newArrayList();
        Map<String, Integer> incomeSerialAmountMap =  tradeReq.getSubIncomeTrades().stream()
                .collect(Collectors.groupingBy(
                        IncomeTradeReq::getIncomeSerial,
                        Collectors.summingInt(IncomeTradeReq::getAmount)
                ));

        String[] incomeSerials = tradeReq.getIncomeSerial().split(",");
        List<WorkOrderRepayReverseWithBLOBs> amountList = Arrays.stream(incomeSerials).map(e -> getRepayReverseWorkOrder(req, workOrderNo, operateDate, e, incomeSerialAmountMap, tradeReq)).collect(Collectors.toList());
        list.addAll(amountList);
        for (IncomeTradeReq incomeTradeReq : tradeReq.getSubIncomeTrades()) {
            list.add(newRepayReverseWorkOrder(incomeTradeReq, req, workOrderNo, operateDate));
        }
        return list;
    }

    private static WorkOrderRepayReverseWithBLOBs newRepayReverseWorkOrder(IncomeTradeReq tradeReq, SubmitReverseWorkOrderReq req, String workOrderNo, Date operateDate) {
        WorkOrderRepayReverseWithBLOBs reverse = new WorkOrderRepayReverseWithBLOBs();
        reverse.setWorkOrderNo(workOrderNo);
        reverse.setWorkOrderType(tradeReq.getWorkOrderType());
        reverse.setMobile(tradeReq.getMobile());
        reverse.setCustomerNo(tradeReq.getCustomerNo());
        reverse.setCustomerName(tradeReq.getCustomerName());
        reverse.setTcCode(tradeReq.getTcCode());
        reverse.setTradeDate(tradeReq.getTradeDate());
        reverse.setIncomeDate(tradeReq.getIncomeDate());
        reverse.setStagePlanNo(tradeReq.getStagePlanNo());
        reverse.setStageOrderNo(tradeReq.getStageOrderNo());
        reverse.setIncomeSerial(tradeReq.getIncomeSerial());
        reverse.setAmount(tradeReq.getAmount());
        reverse.setBank(tradeReq.getBank());
        reverse.setTradeType(tradeReq.getTradeType());
        reverse.setStatus(WorkOrderStatusEnum.APPROVING.toString());
        reverse.setDeductType(tradeReq.getDeductType());
        reverse.setDirection(tradeReq.getDirection());
        reverse.setPayChannel(tradeReq.getPayChannel());
        reverse.setClearingStatus(tradeReq.getClearingStatus());
        reverse.setReverseReason(req.getReverseReason());
        reverse.setOperator(ParameterThreadLocal.getName());
        reverse.setOperateDate(operateDate);
        reverse.setReverseRemark(req.getReverseRemark());
        reverse.setRsv(tradeReq.getRsv());
        reverse.setAttachment(JSON.toJSONString(req.getAttachmentBos()));
        reverse.setAccountTradeId(tradeReq.getAccountTradeId());
        reverse.setType(tradeReq.getType());
        return reverse;
    }

    private static WorkOrderRepayReverseWithBLOBs getRepayReverseWorkOrder(SubmitReverseWorkOrderReq req, String workOrderNo, Date operateDate, String incomeSerial, Map<String, Integer> incomeSerialAmountMap, IncomeTradeReq tradeReq) {
        Integer amount = incomeSerialAmountMap.get(incomeSerial);
        tradeReq.setAmount(amount);
        tradeReq.setIncomeSerial(incomeSerial);
        return newRepayReverseWorkOrder(tradeReq, req, workOrderNo, operateDate);
    }

    public static MetaGetsAccountTradeReq toMetaGetsAccountTradeReq(MetaRepayReverse reverse) {
        MetaGetsAccountTradeReq metaGetsAccountTradeReq = new MetaGetsAccountTradeReq();
        metaGetsAccountTradeReq.setUid(reverse.getUid());
        metaGetsAccountTradeReq.setBizSerial(reverse.getBizSerial());
        metaGetsAccountTradeReq.setAmount(String.valueOf(reverse.getDiff()));

        return metaGetsAccountTradeReq;
    }

    public static List<IncomeTradeReq> toIncomeTradeReqList(List<IncomeTradeResp> incomeTradeResps) {
        if (incomeTradeResps == null) {
            return null;
        }

        List<IncomeTradeReq> list = new ArrayList<>(incomeTradeResps.size());
        for (IncomeTradeResp incomeTradeResp : incomeTradeResps) {
            list.add(incomeTradeRespToIncomeTradeReq(incomeTradeResp));
        }

        return list;
    }

    public static GetRepayAccountTradeReq toGetRepayAccountTradeReq(IncomeTradeQueryReq req) {
        return GetRepayAccountTradeReq.builder().stagePlanNo(req.getStagePlanNo()).incomeSerial(req.getOfflineWorkOrderNo()).build();
    }

    public List<IncomeTradeResp> toIncomeTradeRespList(Collection<RepayReverseAccountTradResp> list) {
        return accountTradeRespConverter.toIncomeTradeRespList(list);
    }

    /**
     * 根据参数分页
     * @param pageNo pageNo
     * @param pageSize pageSize
     * @param list list
     * @param <T> <T>
     * @return List<T>
     */
    public  <T> List<T> getPageListByParam(Integer pageNo, Integer pageSize, List<T> list) {
        int fromIndex = (pageNo-1) * pageSize;
        int toIndex = (pageNo * pageSize > list.size())
                ? list.size() : pageNo * pageSize;

        return (fromIndex > list.size() -1 )
                ? Lists.newArrayList()
                : list.subList(fromIndex, toIndex);
    }

    /**
     * loan里AccountTradeResp转化为还款冲销工单对象
     * @param accountTradeRespPage
     * @param pageNo
     * @param pageSize
     * @return
     */
    public RepayReverseWorkOrderWithUidResp toRepayReverseWorkOrderResp(List<RepayReverseAccountTradResp> accountTradeRespPage,
            Integer pageNo, Integer pageSize) {
        final RepayReverseWorkOrderWithUidResp resp = new RepayReverseWorkOrderWithUidResp();
        accountTradeRespPage.forEach(v -> {
            workOrderCommonService.checkDifferentCompany(v.getUid());
        });
        List<IncomeTradeResp> list = toIncomeTradeRespList(accountTradeRespPage);
        list.forEach(v -> {
            if (StringUtils.isBlank(v.getIncomeSerial())) {
                throw new CjjClientException(12001, "入账流水号为空，请核对数据");
            }
        });
        resp.setList(list.stream().
                // 过滤正在处理的流水记录
                        filter(v -> repayReverseService.isFinishedWorkOrder(v.getAccountTradeId()))
                .collect(Collectors.toList()));
        resp.setTotalAmount(resp.getList().stream().mapToInt(IncomeTradeResp::getAmount).sum());
        int size = resp.getList().size();
        int totalPage = (int) Math.ceil((double) size/pageSize);

        resp.setTotalPages(totalPage);
        resp.setTotalNum(size);
        resp.setUid(size == 0 ? "" : accountTradeRespPage.get(0).getUid());

        //列表分页展示
        resp.setList(getPageListByParam(pageNo, pageSize, resp.getList()));

        List<IncomeTradeResp> resps = resp.getList();
        if (CollectionUtils.isNotEmpty(resps)) {
            resps.forEach(v -> {
                String mobile = workOrderCommonService.desensitization(v.getMobile(), TuominEnum.MOBILE);
                v.setMobile(mobile);
                if (CollectionUtils.isNotEmpty(v.getSubIncomeTrades())) {
                    v.getSubIncomeTrades().forEach(k -> k.setMobile(workOrderCommonService.desensitization(k.getMobile(), TuominEnum.MOBILE)));
                }
            });
        }
        return resp;
    }
    /**
     * loan里AccountTradeResp转化为还款冲销工单对象
     *
     * @param accountTradeRespPage loan里AccountTradeResp
     * @return list
     */
    public List<IncomeTradeResp> toIncomeTradeResps(List<RepayReverseAccountTradResp> accountTradeRespPage) {
        List<IncomeTradeResp> list = toIncomeTradeRespList(accountTradeRespPage);
        list.forEach(v -> {
            if (StringUtils.isBlank(v.getIncomeSerial())) {
                throw new CjjClientException(12001, "入账流水号为空，请核对数据");
            }
        });
        list.stream().
                // 过滤正在处理的流水记录
                        filter(v -> repayReverseService.isFinishedWorkOrder(v.getAccountTradeId()))
                .collect(Collectors.toList());


        if (CollectionUtils.isNotEmpty(list)) {
            list.forEach(v -> {
                String mobile = workOrderCommonService.desensitization(v.getMobile(), TuominEnum.MOBILE);
                v.setMobile(mobile);
                if (CollectionUtils.isNotEmpty(v.getSubIncomeTrades())) {
                    v.getSubIncomeTrades().forEach(k -> k.setMobile(workOrderCommonService.desensitization(k.getMobile(), TuominEnum.MOBILE)));
                }
            });
        }
        return list;
    }




    public GetRepayReverseWorkOrderResp toGetRepayReverseWorkOrderResp(List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs) {
        return new GetRepayReverseWorkOrderResp(toWorkOrderRepayReverse(workOrderRepayReverseWithBLOBs));
    }

    private List<WorkOrderRepayReverse> toWorkOrderRepayReverse(List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs) {
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)) {
            throw new CjjClientException(12001, "请联系相关开发人员或踢退");
        }

        List<WorkOrderRepayReverse> list = new ArrayList<>(workOrderRepayReverseWithBLOBs.size());
        for (WorkOrderRepayReverseWithBLOBs workOrderRepayReverseWithBLOBs1 : workOrderRepayReverseWithBLOBs) {
            list.add(workOrderRepayReverseWithBLOBsToWorkOrderRepayReverse(workOrderRepayReverseWithBLOBs1));
        }

        return list;
    }

    private WorkOrderRepayReverse workOrderRepayReverseWithBLOBsToWorkOrderRepayReverse(WorkOrderRepayReverseWithBLOBs workOrderRepayReverseWithBLOBs) {
        if (workOrderRepayReverseWithBLOBs == null) {
            return null;
        }

        WorkOrderRepayReverse workOrderRepayReverse = new WorkOrderRepayReverse();

        workOrderRepayReverse.setReverseRemark(workOrderRepayReverseWithBLOBs.getReverseRemark());
        workOrderRepayReverse.setRejectReason(workOrderRepayReverseWithBLOBs.getRejectReason());
        workOrderRepayReverse.setId(workOrderRepayReverseWithBLOBs.getId());
        workOrderRepayReverse.setWorkOrderNo(workOrderRepayReverseWithBLOBs.getWorkOrderNo());
        workOrderRepayReverse.setWorkOrderType(workOrderRepayReverseWithBLOBs.getWorkOrderType());
        String mobile = workOrderCommonService.desensitization(workOrderRepayReverseWithBLOBs.getMobile(), TuominEnum.MOBILE);
        if (StringUtils.isNotBlank(mobile)) {
            workOrderRepayReverse.setMobile(mobile);
        } else {
            workOrderRepayReverse.setMobile(workOrderRepayReverseWithBLOBs.getMobile());
        }
        workOrderRepayReverse.setCustomerNo(workOrderRepayReverseWithBLOBs.getCustomerNo());
        workOrderRepayReverse.setCustomerName(workOrderRepayReverseWithBLOBs.getCustomerName());
        workOrderRepayReverse.setTcCode(workOrderRepayReverseWithBLOBs.getTcCode());
        workOrderRepayReverse.setTradeDate(workOrderRepayReverseWithBLOBs.getTradeDate());
        workOrderRepayReverse.setIncomeDate(workOrderRepayReverseWithBLOBs.getIncomeDate());
        workOrderRepayReverse.setStagePlanNo(workOrderRepayReverseWithBLOBs.getStagePlanNo());
        workOrderRepayReverse.setIncomeSerial(workOrderRepayReverseWithBLOBs.getIncomeSerial());
        workOrderRepayReverse.setAmount(workOrderRepayReverseWithBLOBs.getAmount());
        workOrderRepayReverse.setBank(workOrderRepayReverseWithBLOBs.getBank());
        workOrderRepayReverse.setTradeType(workOrderRepayReverseWithBLOBs.getTradeType());
        workOrderRepayReverse.setStatus(workOrderRepayReverseWithBLOBs.getStatus());
        workOrderRepayReverse.setDeductType(workOrderRepayReverseWithBLOBs.getDeductType());
        workOrderRepayReverse.setDirection(workOrderRepayReverseWithBLOBs.getDirection());
        workOrderRepayReverse.setReverseReason(workOrderRepayReverseWithBLOBs.getReverseReason());
        workOrderRepayReverse.setOperator(workOrderRepayReverseWithBLOBs.getOperator());
        workOrderRepayReverse.setOperateDate(workOrderRepayReverseWithBLOBs.getOperateDate());
        workOrderRepayReverse.setAuditor(workOrderRepayReverseWithBLOBs.getAuditor());
        workOrderRepayReverse.setAuditDate(workOrderRepayReverseWithBLOBs.getAuditDate());
        workOrderRepayReverse.setRsv(workOrderRepayReverseWithBLOBs.getRsv());
        workOrderRepayReverse.setAccountTradeId(workOrderRepayReverseWithBLOBs.getAccountTradeId());
        workOrderRepayReverse.setCreatedAt(workOrderRepayReverseWithBLOBs.getCreatedAt());
        workOrderRepayReverse.setUpdatedAt(workOrderRepayReverseWithBLOBs.getUpdatedAt());
        if (StringUtils.isNotBlank(workOrderRepayReverseWithBLOBs.getAttachment())) {
            List<AttachmentBo> attachmentBos = JSON.parseObject(workOrderRepayReverseWithBLOBs.getAttachment(), new TypeReference<List<AttachmentBo>>() {
            });
            workOrderRepayReverse.setAttachmentBos(attachmentBos);
        }
        workOrderRepayReverse.setType(workOrderRepayReverseWithBLOBs.getType());

        return workOrderRepayReverse;
    }


    private static IncomeTradeReq incomeTradeRespToIncomeTradeReq(IncomeTradeResp incomeTradeResp) {
        if (incomeTradeResp == null) {
            return null;
        }

        IncomeTradeReq incomeTradeReq = new IncomeTradeReq();

        incomeTradeReq.setTradeDate(incomeTradeResp.getTradeDate());
        incomeTradeReq.setIncomeDate(incomeTradeResp.getIncomeDate());
        incomeTradeReq.setTcCode(incomeTradeResp.getTcCode());
        incomeTradeReq.setTradeType(incomeTradeResp.getTradeType());
        incomeTradeReq.setAmount(incomeTradeResp.getAmount());
        incomeTradeReq.setMobile(incomeTradeResp.getMobile());
        incomeTradeReq.setCustomerNo(incomeTradeResp.getCustomerNo());
        incomeTradeReq.setCustomerName(incomeTradeResp.getCustomerName());
        incomeTradeReq.setStagePlanNo(incomeTradeResp.getStagePlanNo());
        incomeTradeReq.setBank(incomeTradeResp.getBank());
        incomeTradeReq.setDeductType(incomeTradeResp.getDeductType());
        incomeTradeReq.setSubIncomeTrades(toIncomeTradeReqList(incomeTradeResp.getSubIncomeTrades()));
        incomeTradeReq.setIncomeSerial(incomeTradeResp.getIncomeSerial());
        incomeTradeReq.setWorkOrderType(incomeTradeResp.getWorkOrderType());
        incomeTradeReq.setStatus(incomeTradeResp.getStatus());
        incomeTradeReq.setDirection(incomeTradeResp.getDirection());

        return incomeTradeReq;
    }

}
