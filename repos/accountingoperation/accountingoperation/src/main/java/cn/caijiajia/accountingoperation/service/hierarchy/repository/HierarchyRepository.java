package cn.caijiajia.accountingoperation.service.hierarchy.repository;

import cn.caijiajia.accountingoperation.common.bo.hierarchy.*;
import cn.caijiajia.accountingoperation.common.req.hierarchy.BpmHierarchyRepaymentReq;
import cn.caijiajia.accountingoperation.common.req.hierarchy.HierarchyRepaymentReq;
import cn.caijiajia.accountingoperation.common.req.hierarchy.ListPageReq;
import cn.caijiajia.accountingoperation.common.resp.hierarchy.GetHierarchyTableListResp;
import cn.caijiajia.accountingoperation.common.resp.hierarchy.HierarchyOrderResp;
import cn.caijiajia.accountingoperation.common.resp.hierarchy.HierarchyRepaymentResp;
import cn.caijiajia.accountingoperation.common.resp.hierarchy.PageResultResp;
import cn.caijiajia.accountingoperation.domain.HierarchyOrder;
import cn.caijiajia.accountingoperation.domain.HierarchyRepaymentEntry;
import cn.caijiajia.accountingoperation.domain.HierarchyRepaymentEntryExample;
import cn.caijiajia.accountingoperation.mapper.HierarchyOrderMapper;
import cn.caijiajia.accountingoperation.mapper.HierarchyRepaymentEntryMapper;
import cn.caijiajia.accountingoperation.service.hierarchy.FlowRpcHierarchyRepaymentService;
import cn.caijiajia.accountingoperation.service.hierarchy.base.HierarchyStatus;
import cn.caijiajia.accountingoperation.util.HierarchyContentcomparisonUtil;
import cn.caijiajia.accountingoperation.util.HierarchyOderParsingUtil;
import cn.caijiajia.accountingoperation.util.HierarchyTradeLogUpdateUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.tradecommon.tradelog.constant.ActionTypes;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * <p>
 * Date: 2020-10-26
 * Time: 3:26 下午
 *
 * @author liuxinkai
 */
@Slf4j
@Component
public class HierarchyRepository {

    public static final String BIZTYP = "还款入账顺序";
    public static final String SYSTENCODE = "accountingoperation";

    private static final String ADDFLOW = "ADDFLOW";
    private static final String UPDATEFLOW = "UPDATEFLOW";
    private static final String DISABLEORENABLE = "DISABLEORENABLE";


    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private HierarchyOrderMapper hierarchyOrderMapper;
    @Autowired
    private HierarchyTradeLogUpdateUtil hierarchyTradeLogUpdateUtil;
    @Autowired
    private HierarchyRepaymentEntryMapper hierarchyRepaymentEntryMapper;
    @Autowired
    private FlowRpcHierarchyRepaymentService flowRpcHierarchyRepaymentService;

    /**
     * @param hierarchyRepaymentEntryReq
     * @description 添加方法
     */
    @Transactional(rollbackFor = Exception.class,transactionManager = "transactionManager0")
    public void addHierarchy(HierarchyRepaymentReq hierarchyRepaymentEntryReq) {


        HierarchyRepaymentEntry hierarchyRepaymentEntry = modelMapper.map(hierarchyRepaymentEntryReq, HierarchyRepaymentEntry.class);
        //审批状态为待审批
        hierarchyRepaymentEntry.setStart(HierarchyStatus.STATUS_INIT);
        hierarchyRepaymentEntry.setFlage(HierarchyStatus.STATUS_INIT);
        hierarchyRepaymentEntryMapper.insertSelective(hierarchyRepaymentEntry);

        Integer id = hierarchyRepaymentEntry.getId();
        HierarchyRepaymentEntry afterJsonString = hierarchyRepaymentEntryMapper.selectByPrimaryKey(id);

        hierarchyTradeLogUpdateUtil.addHierarchyTradeLog(id.toString(), "", JSON.toJSONString(afterJsonString), ActionTypes.ADD);

        BpmHierarchyRepaymentBo bpmHierarchyRepaymentBo = modelMapper.map(afterJsonString, BpmHierarchyRepaymentBo.class);
        BpmHierarchyRepaymentReq bpmHierarchyRepaymentReq = new BpmHierarchyRepaymentReq();
        BpmAddHierarchyRepaymentBo addBpmHierarchyRepaymentBo = BpmAddHierarchyRepaymentBo.builder()
                .hierarchy_Repayment_Code(bpmHierarchyRepaymentBo.getHierarchyRepaymentEntryCode())
                .hierarchy_Repayment_Name(bpmHierarchyRepaymentBo.getHierarchyRepaymentEntryName())
                .hierarchy_Repayment_Desciption(bpmHierarchyRepaymentBo.getHierarchyRepaymentEntryDesciption())
                .hierarchy_Repayment_Order(bpmHierarchyRepaymentBo.getHierarchyRepaymentEntryOrder()).build();
        bpmHierarchyRepaymentReq.setAddBpmHierarchyRepaymentBo(addBpmHierarchyRepaymentBo);
        flowRpcHierarchyRepaymentService.sendApproval(null, bpmHierarchyRepaymentReq, afterJsonString.getCreatedBy(), HierarchyRepository.ADDFLOW);


    }

    @Transactional(rollbackFor = Exception.class,transactionManager = "transactionManager0")
    public void updateHierarchy(HierarchyRepaymentReq hierarchyRepaymentEntryReq) {

        HierarchyRepaymentEntry hierarchyRepaymentEntry = modelMapper.map(hierarchyRepaymentEntryReq, HierarchyRepaymentEntry.class);

        //前数据
        HierarchyRepaymentEntryExample entryExample = new HierarchyRepaymentEntryExample();
        HierarchyRepaymentEntryExample.Criteria criteria = entryExample.createCriteria();
        criteria.andHierarchyRepaymentEntryCodeEqualTo(hierarchyRepaymentEntryReq.getHierarchyRepaymentEntryCode());
        HierarchyRepaymentEntry beforeJsonString = hierarchyRepaymentEntryMapper.selectByExample(entryExample).get(0);

        Integer id = beforeJsonString.getId();
        //后数据
        hierarchyRepaymentEntry.setId(id);
        HierarchyRepaymentEntry afterJsonString = hierarchyRepaymentEntry;
        if (HierarchyContentcomparisonUtil.HierarchyContentcomparison(beforeJsonString, afterJsonString)) {
            throw new CjjClientException(422, "修改失败，未修改还款顺序内容");
        } else if (beforeJsonString.getFlage().equals("1")) {
            throw new CjjClientException(422, "工单正在审批中");
        } else {
            beforeJsonString.setFlage("1");
            hierarchyRepaymentEntryMapper.updateByPrimaryKeySelective(beforeJsonString);
            hierarchyTradeLogUpdateUtil.addHierarchyTradeLog(id.toString(), JSON.toJSONString(beforeJsonString), JSON.toJSONString(afterJsonString), ActionTypes.UPDATE);

            //之前
            BpmHierarchyRepaymentReq bpmBefore = new BpmHierarchyRepaymentReq();
            BpmHierarchyRepaymentBo bpmBeforeHierarchyRepaymentBo = modelMapper.map(beforeJsonString, BpmHierarchyRepaymentBo.class);
            bpmBefore.setBpmHierarchyRepaymentBo(bpmBeforeHierarchyRepaymentBo);
            //之后
            BpmHierarchyRepaymentReq bpmAfter = new BpmHierarchyRepaymentReq();
            BpmHierarchyRepaymentBo bpmAfterHierarchyRepaymentBo = modelMapper.map(afterJsonString, BpmHierarchyRepaymentBo.class);
            bpmAfter.setBpmHierarchyRepaymentBo(bpmAfterHierarchyRepaymentBo);

            flowRpcHierarchyRepaymentService.sendApproval(bpmBefore, bpmAfter, afterJsonString.getUpdatedBy(), HierarchyRepository.UPDATEFLOW);
        }
    }

    /**
     * 通过ID查询相关数据
     *
     * @param id
     * @return HierarchyRepaymentEntryReq
     */
    public HierarchyRepaymentResp hierarchyFindById(Integer id) {
        HierarchyRepaymentEntry hierarchyRepaymentEntry = hierarchyRepaymentEntryMapper.selectByPrimaryKey(id);
        HierarchyRepaymentResp hierarchyRepaymentResp = modelMapper.map(hierarchyRepaymentEntry, HierarchyRepaymentResp.class);
        return hierarchyRepaymentResp;
    }

    /**
     * @param listPageBo
     * @return PageResultResp
     * @description 列表分页
     */
    public PageResultResp hierarchylistPage(ListPageReq listPageBo) {
        String orderBy = "updated_at" + " desc";
        PageHelper.startPage(listPageBo.getPageNo(), listPageBo.getPageSize(),orderBy);
        HierarchyRepaymentEntryExample hierarchyRepaymentEntryExample = new HierarchyRepaymentEntryExample();
        HierarchyRepaymentEntryExample.Criteria criteria = hierarchyRepaymentEntryExample.createCriteria();
        if (StringUtils.isNotEmpty(listPageBo.getHierarchyRepaymentEntryCode())) {
            criteria.andHierarchyRepaymentEntryCodeLike(listPageBo.getHierarchyRepaymentEntryCode());
        }
        if (StringUtils.isNotEmpty(listPageBo.getHierarchyRepaymentEntryName())) {
            criteria.andHierarchyRepaymentEntryNameLike(listPageBo.getHierarchyRepaymentEntryName());
        }
        if (StringUtils.isNotEmpty(listPageBo.getHierarchyRepaymentEntryStatus())) {
            criteria.andStartEqualTo(listPageBo.getHierarchyRepaymentEntryStatus());
        }
        criteria.andStartNotEqualTo(HierarchyStatus.STATUS_REJECTED);
        Page<HierarchyRepaymentEntry> listPage = (Page<HierarchyRepaymentEntry>) hierarchyRepaymentEntryMapper.selectByExample(hierarchyRepaymentEntryExample);

        PageResultBo pageResultBo = new PageResultBo(listPage.getTotal(), ConvertUtils.convertByMapper(listPage.getResult(), HierarchyRepaymentBo.class, modelMapper));

        return new PageResultResp(pageResultBo);
    }


    public HierarchyOrderResp hierarchyOrderList() {
        List<HierarchyOrder> hierarchyOrderList = hierarchyOrderMapper.selectByExample(null);
        HierarchyOrderResp resp = new HierarchyOrderResp();
        resp.setHierarchyOrderBos(ConvertUtils.convertByMapper(hierarchyOrderList, HierarchyOrderBo.class, modelMapper));
        return resp;
    }
    @Transactional(rollbackFor = Exception.class,transactionManager = "transactionManager0")
    public void deleteHierarchy(Integer id) {
        HierarchyRepaymentEntry beforeJsonStringHierarchyRepaymentEntry = hierarchyRepaymentEntryMapper.selectByPrimaryKey(id);
        if (beforeJsonStringHierarchyRepaymentEntry != null) {
            hierarchyTradeLogUpdateUtil.addHierarchyTradeLog(id.toString(), JSON.toJSONString(beforeJsonStringHierarchyRepaymentEntry), "", ActionTypes.DELETE);
            hierarchyRepaymentEntryMapper.deleteByPrimaryKey(id);
        }

    }

    public GetHierarchyTableListResp hierarchyTableList() {
        GetHierarchyTableListResp hierarchyFindByCodeResp = new GetHierarchyTableListResp();

        HierarchyRepaymentEntryExample hierarchyRepaymentEntryExample = new HierarchyRepaymentEntryExample();
        HierarchyRepaymentEntryExample.Criteria criteria = hierarchyRepaymentEntryExample.createCriteria();
        criteria.andStartNotIn(Arrays.asList(HierarchyStatus.STATUS_INIT, HierarchyStatus.STATUS_REJECTED,HierarchyStatus.STATUS_STOPPED));
        List<HierarchyRepaymentEntry> repaymentEntryList = hierarchyRepaymentEntryMapper.selectByExample(hierarchyRepaymentEntryExample);
        repaymentEntryList
                .stream()
                .map( hierarchyRepaymentBo -> {
                    String hierarchyRepaymentEntryOrder = hierarchyRepaymentBo.getHierarchyRepaymentEntryOrder();
                    String entryOrdersCaption = HierarchyOderParsingUtil.sendParseCharactersentryOrdersCaption(hierarchyRepaymentEntryOrder);
                    hierarchyRepaymentBo.setEntryOrdersCaption(entryOrdersCaption);
                    return hierarchyRepaymentBo;
                })
                .collect(Collectors.toList());

        repaymentEntryList.stream().forEach(item -> hierarchyFindByCodeResp.addOption(item.getHierarchyRepaymentEntryCode(), item.getHierarchyRepaymentEntryName(), item.getHierarchyRepaymentEntryDesciption(), item.getHierarchyRepaymentEntryOrder(),item.getEntryOrdersCaption()));


        return hierarchyFindByCodeResp;
    }

    public HierarchyRepaymentResp hierarchyFindByCode(String code) {
        HierarchyRepaymentEntryExample hierarchyRepaymentEntryExample = new HierarchyRepaymentEntryExample();
        HierarchyRepaymentEntryExample.Criteria criteria = hierarchyRepaymentEntryExample.createCriteria();
        criteria.andHierarchyRepaymentEntryCodeEqualTo(code);
        List<HierarchyRepaymentEntry> repaymentEntryList = hierarchyRepaymentEntryMapper.selectByExample(hierarchyRepaymentEntryExample);
        HierarchyRepaymentEntry hierarchyRepaymentEntry = repaymentEntryList.get(0);
        HierarchyRepaymentResp hierarchyRepaymentResp = modelMapper.map(hierarchyRepaymentEntry, HierarchyRepaymentResp.class);
        return hierarchyRepaymentResp;
    }

    @Transactional(rollbackFor = Exception.class,transactionManager = "transactionManager0")
    public void disableOrEnable(String code, boolean enabled) {
        HierarchyRepaymentEntryExample hierarchyRepaymentEntryExample = new HierarchyRepaymentEntryExample();
        HierarchyRepaymentEntryExample.Criteria criteria = hierarchyRepaymentEntryExample.createCriteria();
        criteria.andHierarchyRepaymentEntryCodeEqualTo(code);
        List<HierarchyRepaymentEntry> repaymentEntryList = hierarchyRepaymentEntryMapper.selectByExample(hierarchyRepaymentEntryExample);
        HierarchyRepaymentEntry before = repaymentEntryList.get(0);

        if (!before.getFlage().equals("1")) {
            before.setFlage("1");
            hierarchyRepaymentEntryMapper.updateByPrimaryKey(before);

            if (enabled && HierarchyStatus.STATUS_STOPPED.equals(before.getStart()) == false) {
                throw new CjjClientException(422, "当前状态不符合停用条件,请确认");
            }

            if (!enabled && HierarchyStatus.STATUS_AUDITED.equals(before.getStart()) == false) {
                throw new CjjClientException(422, "当前状态不符合启用条件,请确认");
            }

            HierarchyRepaymentEntry after = modelMapper.map(before, HierarchyRepaymentEntry.class);
            after.setStart(enabled ? HierarchyStatus.STATUS_AUDITED : HierarchyStatus.STATUS_STOPPED);
            String start = after.getStart();
            if (after.getStart().equals("1")) {
                after.setStart("启用");
            } else {
                after.setStart("停用");
            }
            hierarchyTradeLogUpdateUtil.addHierarchyTradeLog(before.getId().toString(), JSON.toJSONString(before), JSON.toJSONString(after), "DISABLEORENABLE");

            BpmHierarchyRepaymentReq bpmHierarchyRepaymentReq = new BpmHierarchyRepaymentReq();
            BpmAddHierarchyRepaymentBo addBpmHierarchyRepaymentBo = BpmAddHierarchyRepaymentBo.builder()
                    .hierarchy_Repayment_Code(after.getHierarchyRepaymentEntryCode())
                    .hierarchy_Repayment_Name(after.getHierarchyRepaymentEntryName())
                    .hierarchy_Repayment_Desciption(after.getHierarchyRepaymentEntryDesciption())
                    .hierarchy_Repayment_Order(after.getHierarchyRepaymentEntryOrder())
                    .start(after.getStart())
                    .build();

            bpmHierarchyRepaymentReq.setAddBpmHierarchyRepaymentBo(addBpmHierarchyRepaymentBo);
            flowRpcHierarchyRepaymentService.sendApproval(null, bpmHierarchyRepaymentReq, after.getCreatedBy(), HierarchyRepository.DISABLEORENABLE);

        } else {
            throw new CjjClientException(422, "工单正在审批中");
        }
    }

    public GetHierarchyTableListResp productHierarchyTableList() {

        GetHierarchyTableListResp hierarchyFindByCodeResp = new GetHierarchyTableListResp();
        HierarchyRepaymentEntryExample hierarchyRepaymentEntryExample = new HierarchyRepaymentEntryExample();
        HierarchyRepaymentEntryExample.Criteria criteria = hierarchyRepaymentEntryExample.createCriteria();
        criteria.andStartNotIn(Arrays.asList(HierarchyStatus.STATUS_INIT, HierarchyStatus.STATUS_REJECTED));
        List<HierarchyRepaymentEntry> repaymentEntryList = hierarchyRepaymentEntryMapper.selectByExample(hierarchyRepaymentEntryExample);

        repaymentEntryList
                .stream()
                .map( hierarchyRepaymentBo -> {
                    String hierarchyRepaymentEntryOrder = hierarchyRepaymentBo.getHierarchyRepaymentEntryOrder();
                    String entryOrdersCaption = HierarchyOderParsingUtil.sendParseCharactersentryOrdersCaption(hierarchyRepaymentEntryOrder);
                    hierarchyRepaymentBo.setEntryOrdersCaption(entryOrdersCaption);
                    return hierarchyRepaymentBo;
                })
                .collect(Collectors.toList());
        repaymentEntryList.stream().forEach(item -> hierarchyFindByCodeResp.addOption(item.getHierarchyRepaymentEntryCode(), item.getHierarchyRepaymentEntryName(), item.getHierarchyRepaymentEntryDesciption(), item.getHierarchyRepaymentEntryOrder(),item.getEntryOrdersCaption()));
        return hierarchyFindByCodeResp;

    }
}
