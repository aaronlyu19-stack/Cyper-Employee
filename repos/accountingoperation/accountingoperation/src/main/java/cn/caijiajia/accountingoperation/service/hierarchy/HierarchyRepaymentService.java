package cn.caijiajia.accountingoperation.service.hierarchy;

import cn.caijiajia.accountingoperation.common.req.hierarchy.HierarchyRepaymentReq;
import cn.caijiajia.accountingoperation.common.req.hierarchy.HierarchyReq;
import cn.caijiajia.accountingoperation.common.req.hierarchy.ListPageReq;
import cn.caijiajia.accountingoperation.common.resp.hierarchy.GetHierarchyTableListResp;
import cn.caijiajia.accountingoperation.common.resp.hierarchy.HierarchyOrderResp;
import cn.caijiajia.accountingoperation.common.resp.hierarchy.HierarchyRepaymentResp;
import cn.caijiajia.accountingoperation.common.resp.hierarchy.PageResultResp;
import cn.caijiajia.accountingoperation.domain.HierarchyRepaymentEntry;
import cn.caijiajia.accountingoperation.domain.HierarchyRepaymentEntryExample;
import cn.caijiajia.accountingoperation.mapper.HierarchyRepaymentEntryMapper;
import cn.caijiajia.accountingoperation.service.hierarchy.repository.HierarchyRepository;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description:还款入账顺序
 * User: SiYao
 * Date: 2020-10-22
 * Time: 1:55 下午
 *
 * @author liuxinkai
 */
@Service
@Slf4j
public class HierarchyRepaymentService {

    @Autowired
    private HierarchyRepository hierarchyRepository;
    @Autowired
    private HierarchyRepaymentEntryMapper hierarchyRepaymentEntryMapper;


    /**
     * @param listPageReq
     * @return PageResultResp
     * @description 分页列表查询
     */
    public PageResultResp hierarchylistPage(ListPageReq listPageReq) {
        return hierarchyRepository.hierarchylistPage(listPageReq);
    }

    /**
     * 通过ID查询数据
     *
     * @param hierarchyReq
     * @return HierarchyRepaymentEntryResp
     */
    public HierarchyRepaymentResp hierarchyFindById(HierarchyReq hierarchyReq) {
        return hierarchyRepository.hierarchyFindById(hierarchyReq.getId());
    }

    /**
     * @return List<HierarchyOrder>
     * @description 查询入账顺序列表接口
     */
    public HierarchyOrderResp hierarchyOrderList() {
        return hierarchyRepository.hierarchyOrderList();
    }

    /**
     * @param hierarchyRepaymentEntryReq
     * @description 添加或更新还款入账顺序数据
     */
    public void saveAndUpdate(HierarchyRepaymentReq hierarchyRepaymentEntryReq) {
        HierarchyRepaymentEntryExample example = new HierarchyRepaymentEntryExample();
        HierarchyRepaymentEntryExample.Criteria criteria = example.createCriteria();
        criteria.andHierarchyRepaymentEntryCodeEqualTo(hierarchyRepaymentEntryReq.getHierarchyRepaymentEntryCode());
        List<HierarchyRepaymentEntry> repaymentEntryList = hierarchyRepaymentEntryMapper.selectByExample(example);
        if (repaymentEntryList.size()>0) {
            if(repaymentEntryList.get(0).getStart().equals("0")){
                new CjjClientException(422,"请不要重复添加相同的入账顺序,该条入账顺序正在审批中");
            }else {
                hierarchyRepository.updateHierarchy(hierarchyRepaymentEntryReq);
            }
        } else {
            hierarchyRepository.addHierarchy(hierarchyRepaymentEntryReq);
        }
    }

    /**
     * 根据ID删除还款入账顺序数据接口
     *
     * @param hierarchyReq
     */
    public void deleteHierarchy(HierarchyReq hierarchyReq) {
        hierarchyRepository.deleteHierarchy(hierarchyReq.getId());
    }


    public GetHierarchyTableListResp hierarchyTableList() {
        return hierarchyRepository.hierarchyTableList();
    }

    /**
     * 根据code 查询
     *
     * @param hierarchyReq
     * @return HierarchyRepaymentResp
     */
    public HierarchyRepaymentResp hierarchyFindByCode(HierarchyReq hierarchyReq) {
        return hierarchyRepository.hierarchyFindByCode(hierarchyReq.getCode());
    }

    /**
     * 启用or停用还款入账顺序
     * @param hierarchyReq
     */
    public void disableOrEnable(HierarchyReq hierarchyReq) {
        hierarchyRepository.disableOrEnable(hierarchyReq.getCode(),hierarchyReq.isEnabled());
    }

    public GetHierarchyTableListResp productHierarchyTableList() {
        return hierarchyRepository.productHierarchyTableList();
    }
}
